package com.moviestreaming.core.auth;

import com.moviestreaming.common.api.LoginResultDTO;
import com.moviestreaming.common.api.UserDTO;
import com.moviestreaming.data.SessionRepository;
import com.moviestreaming.data.UserRepository;
import com.moviestreaming.data.model.Session;
import com.moviestreaming.data.model.UserAccount;

import java.time.Duration;

public class AuthService {

    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_USER = "USER";

    private static final Duration SESSION_TTL = Duration.ofHours(2);

    private final UserRepository userRepository;
    private final SessionRepository sessionRepository;

    public AuthService(UserRepository userRepository, SessionRepository sessionRepository) {
        this.userRepository = userRepository;
        this.sessionRepository = sessionRepository;
    }

    public UserDTO register(String email, String password) {
        validateCredentials(email, password);
        if (userRepository.existsByEmail(email)) {
            throw new AuthenticationException("An account with this email already exists");
        }
        String salt = PasswordHasher.newSalt();
        String hash = PasswordHasher.hash(password, salt);
        UserAccount account = userRepository.save(email, hash, salt, ROLE_USER);
        return toDto(account);
    }

    public LoginResultDTO login(String email, String password) {
        validateCredentials(email, password);
        UserAccount account = userRepository.findByEmail(email)
                .orElseThrow(() -> new AuthenticationException("Invalid email or password"));

        if (!PasswordHasher.matches(password, account.getPasswordSalt(), account.getPasswordHash())) {
            throw new AuthenticationException("Invalid email or password");
        }

        Session session = sessionRepository.create(account.getId(), SESSION_TTL);
        return new LoginResultDTO(session.getSessionId(), toDto(account));
    }

    public void logout(String sessionId) {
        sessionRepository.revoke(sessionId);
    }

    public UserDTO validateSession(String sessionId) {
        Session session = sessionRepository.findValid(sessionId)
                .orElseThrow(() -> new AccessDeniedException("Session is missing, expired, or revoked"));
        UserAccount account = userRepository.findById(session.getUserId())
                .orElseThrow(() -> new AccessDeniedException("Session refers to an unknown user"));
        return toDto(account);
    }

    /** Validates the session AND requires the resolved user to hold {@code role}. */
    public UserDTO requireRole(String sessionId, String role) {
        UserDTO user = validateSession(sessionId);
        if (!role.equals(user.getRole())) {
            throw new AccessDeniedException("This action requires the " + role + " role");
        }
        return user;
    }

    private void validateCredentials(String email, String password) {
        if (email == null || email.isBlank() || !email.contains("@")) {
            throw new AuthenticationException("A valid email is required");
        }
        if (password == null || password.length() < 8) {
            throw new AuthenticationException("Password must be at least 8 characters");
        }
    }

    private UserDTO toDto(UserAccount account) {
        return new UserDTO(account.getId(), account.getEmail(), account.getRole());
    }
}
