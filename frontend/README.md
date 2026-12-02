# MovieStreaming frontend

React + Vite, dark theme, no UI framework. Talks to the REST API at
`http://localhost:8080/api` using the session cookie (`credentials: 'include'`).

## Running

1. Start the Server JVM (binds RMI on port 1099) **from the `server/` directory**, so its
   default config path (`resource/executors.xml`, external to the jar - edit pool sizes there
   without rebuilding) resolves correctly:
   ```
   cd server
   java -cp "../common/build/libs/common-1.0.0.jar;../data/build/libs/data-1.0.0.jar;../core/build/libs/core-1.0.0.jar;build/libs/server-1.0.0.jar" com.moviestreaming.server.ServerApp
   ```
   Running from elsewhere? Point at the file explicitly: `-Dexecutors.config=/path/to/server/resource/executors.xml`.

   Seeded accounts: `admin@moviestreaming.local` / `admin1234` (ADMIN),
   `user@moviestreaming.local` / `user1234` (USER).

2. Deploy `restservice`'s WAR to a Tomcat listening on port 8080 (`./gradlew :restservice:war`,
   output at `restservice/build/libs/MovieStreaming.war`).

3. From this directory:
   ```
   npm install
   npm run dev
   ```
   Opens on `http://localhost:5173`. The backend's `CorsFilter` only allow-lists
   that origin - if you change the dev port, update
   `restservice/.../rest/filter/CorsFilter.java` too.

## Pages

- `/` - catalog browse/search; admins also get an inline add-movie form and delete buttons.
- `/login`, `/register`
- `/admin` - live executor pool stats (core/max/active/queued), editable by an admin; ADMIN-only route.
