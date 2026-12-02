package com.moviestreaming.server;

import com.moviestreaming.common.api.MovieDTO;
import com.moviestreaming.core.MovieService;
import com.moviestreaming.core.auth.AuthService;
import com.moviestreaming.core.auth.PasswordHasher;
import com.moviestreaming.core.media.MediaService;
import com.moviestreaming.core.playback.PlaybackAuthorizationService;
import com.moviestreaming.core.subscription.SubscriptionService;
import com.moviestreaming.data.PlanRepository;
import com.moviestreaming.data.UserRepository;
import com.moviestreaming.data.connection.DataSourceFactory;
import com.moviestreaming.data.model.Plan;
import com.moviestreaming.data.repository.JdbcMediaJobRepository;
import com.moviestreaming.data.repository.JdbcMovieRepository;
import com.moviestreaming.data.repository.JdbcPaymentRequestRepository;
import com.moviestreaming.data.repository.JdbcPlanRepository;
import com.moviestreaming.data.repository.JdbcSessionRepository;
import com.moviestreaming.data.repository.JdbcStreamVariantRepository;
import com.moviestreaming.data.repository.JdbcSubscriptionRepository;
import com.moviestreaming.data.repository.JdbcUserRepository;
import com.moviestreaming.server.config.ExecutorConfig;
import com.moviestreaming.server.config.ExecutorConfigLoader;
import com.moviestreaming.server.config.ExecutorRegistry;
import com.moviestreaming.server.config.PaymentConfig;
import org.flywaydb.core.Flyway;

import java.math.BigDecimal;
import javax.sql.DataSource;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class ServerApp {
	private static final int RMI_PORT = 1099;
	private static final String SERVICE_NAME = "CoreServer";

	/** Default locations, relative to the working directory the bat launcher runs from. */
	private static final String DEFAULT_EXECUTOR_CONFIG_PATH = "resource/executors.xml";
	private static final String DEFAULT_DB_URL = "jdbc:hsqldb:hsql://localhost:9001/moviestreaming;shutdown=true";
	private static final String DEFAULT_MIGRATIONS_PATH = "resource/migrations";
	private static final String DEFAULT_PAYMENT_CONFIG_PATH = "resource/payment.properties";

	private static final int DB_CONNECT_ATTEMPTS = 5;
	private static final int DB_CONNECT_RETRY_DELAY_SECONDS = 2;

	public static void main(String[] args) {

		try {
			System.out.println("Starting Movie Streaming Server...");

			Path executorConfigPath = Paths.get(
					System.getProperty("executors.config", DEFAULT_EXECUTOR_CONFIG_PATH));
			List<ExecutorConfig> executorConfigs = ExecutorConfigLoader.loadFromFile(executorConfigPath);
			ExecutorRegistry executorRegistry = new ExecutorRegistry(executorConfigs);
			System.out.println("Loaded " + executorConfigs.size() + " executor(s) from " + executorConfigPath.toAbsolutePath());

			String dbUrl = System.getProperty("db.url", DEFAULT_DB_URL);
			String migrationsPath = System.getProperty("migrations.path", DEFAULT_MIGRATIONS_PATH);

			DataSource dataSource = DataSourceFactory.create(dbUrl);
			waitForDatabase(dataSource, dbUrl);

			int appliedMigrations = Flyway.configure()
					.dataSource(dataSource)
					.locations("filesystem:" + migrationsPath)
					.load()
					.migrate()
					.migrationsExecuted;
			System.out.println("Database: " + dbUrl + " (" + appliedMigrations + " migration(s) applied this run)");

			JdbcMovieRepository movieRepository = new JdbcMovieRepository(dataSource);
			MovieService movieService = new MovieService(movieRepository);
			seedMoviesIfEmpty(movieService);

			JdbcUserRepository userRepository = new JdbcUserRepository(dataSource);
			JdbcSessionRepository sessionRepository = new JdbcSessionRepository(dataSource);
			AuthService authService = new AuthService(userRepository, sessionRepository);
			seedUsersIfMissing(userRepository);

			JdbcPlanRepository planRepository = new JdbcPlanRepository(dataSource);
			JdbcPaymentRequestRepository paymentRequestRepository = new JdbcPaymentRequestRepository(dataSource);
			JdbcSubscriptionRepository subscriptionRepository = new JdbcSubscriptionRepository(dataSource);
			SubscriptionService subscriptionService = new SubscriptionService(
					planRepository, paymentRequestRepository, subscriptionRepository, dataSource);
			seedPlansIfEmpty(planRepository);

			Path paymentConfigPath = Paths.get(
					System.getProperty("payment.config", DEFAULT_PAYMENT_CONFIG_PATH));
			PaymentConfig paymentConfig = PaymentConfig.loadFromFile(paymentConfigPath);

			JdbcMediaJobRepository mediaJobRepository = new JdbcMediaJobRepository(dataSource);
			JdbcStreamVariantRepository streamVariantRepository = new JdbcStreamVariantRepository(dataSource);
			MediaService mediaService = new MediaService(mediaJobRepository, streamVariantRepository);
			PlaybackAuthorizationService playbackAuthorizationService =
					new PlaybackAuthorizationService(subscriptionRepository, streamVariantRepository);

			AuditLog auditLog = new AuditLog();

			ServerImpl server = new ServerImpl(movieService, authService, subscriptionService, mediaService,
					playbackAuthorizationService, paymentConfig, executorRegistry, auditLog);

			Registry registry = LocateRegistry.createRegistry(RMI_PORT);
			registry.rebind(SERVICE_NAME, server);

			System.out.println("RMI Registry started on port " + RMI_PORT);
			System.out.println("CoreServer bound with name: " + SERVICE_NAME);
			System.out.println("Seeded users (if not already present): admin@moviestreaming.local / admin1234 (ADMIN), user@moviestreaming.local / user1234 (USER)");
			System.out.println("Movie Streaming Server is ready.");

		} catch (Exception e) {
			System.err.println("Failed to start Movie Streaming Server.");

			e.printStackTrace();
		}
	}

	/**
	 * Retries the first connection a few times (covers "I started the DB server and this JVM
	 * almost together") before failing with a specific, actionable message instead of a raw
	 * HikariCP timeout buried in a stack trace - this only matters for the hsql:// server-mode
	 * URL, where a separate process must already be listening (see run-db-server.bat).
	 */
	private static void waitForDatabase(DataSource dataSource, String dbUrl) {
		SQLException lastFailure = null;
		for (int attempt = 1; attempt <= DB_CONNECT_ATTEMPTS; attempt++) {
			try (Connection connection = dataSource.getConnection()) {
				return;
			} catch (SQLException e) {
				lastFailure = e;
				if (attempt < DB_CONNECT_ATTEMPTS) {
					System.out.println("Database not reachable yet (attempt " + attempt + "/" + DB_CONNECT_ATTEMPTS
							+ "), retrying in " + DB_CONNECT_RETRY_DELAY_SECONDS + "s...");
					sleep(DB_CONNECT_RETRY_DELAY_SECONDS);
				}
			}
		}
		System.err.println("Could not reach the database at " + dbUrl + " after " + DB_CONNECT_ATTEMPTS + " attempts.");
		System.err.println("If this URL points at HSQLDB server mode, start it first: server/run-db-server.bat");
		System.err.println("Underlying error: " + (lastFailure != null ? lastFailure.getMessage() : "unknown"));
		System.exit(1);
	}

	private static void sleep(int seconds) {
		try {
			Thread.sleep(seconds * 1000L);
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		}
	}

	/** The DB persists across restarts now, so seeding must be idempotent - re-running this must not duplicate rows. */
	private static void seedMoviesIfEmpty(MovieService movieService) {
		if (!movieService.getAllMovies().isEmpty()) {
			return;
		}
		movieService.addMovie(new MovieDTO(0, "The Signal", "Sci-Fi", 2021));
		movieService.addMovie(new MovieDTO(0, "Quiet Harbor", "Drama", 2019));
		movieService.addMovie(new MovieDTO(0, "Last Light", "Thriller", 2023));
	}

	private static void seedPlansIfEmpty(PlanRepository planRepository) {
		if (!planRepository.findAll().isEmpty()) {
			return;
		}
		planRepository.insert(new Plan(0, "Basic", new BigDecimal("199.00"), "MONTHLY", "720p", 1, true));
		planRepository.insert(new Plan(0, "Premium", new BigDecimal("499.00"), "MONTHLY", "1080p", 4, true));
	}

	private static void seedUsersIfMissing(UserRepository userRepository) {
		if (!userRepository.existsByEmail("admin@moviestreaming.local")) {
			String adminSalt = PasswordHasher.newSalt();
			userRepository.save("admin@moviestreaming.local",
					PasswordHasher.hash("admin1234", adminSalt), adminSalt, AuthService.ROLE_ADMIN);
		}
		if (!userRepository.existsByEmail("user@moviestreaming.local")) {
			String userSalt = PasswordHasher.newSalt();
			userRepository.save("user@moviestreaming.local",
					PasswordHasher.hash("user1234", userSalt), userSalt, AuthService.ROLE_USER);
		}
	}
}
