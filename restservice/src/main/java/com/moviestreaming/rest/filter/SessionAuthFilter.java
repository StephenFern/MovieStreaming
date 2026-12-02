package com.moviestreaming.rest.filter;

import com.moviestreaming.common.api.UserDTO;
import com.moviestreaming.rest.cache.SessionCache;
import com.moviestreaming.rest.client.RmiConnector;

import java.util.Optional;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * Resolves the {@code session_id} cookie against the Server JVM and stores
 * the result as request attributes ({@code currentUser}, {@code sessionId})
 * for resources to read. This is a convenience early-reject only - the
 * Server JVM re-validates the raw session id on every mutating RMI call,
 * so it stays the authoritative check per the architecture baseline.
 */
public class SessionAuthFilter implements Filter {

    public static final String ATTR_USER = "currentUser";
    public static final String ATTR_SESSION_ID = "sessionId";

    public static final String SESSION_COOKIE_NAME = "session_id";

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        if ("OPTIONS".equalsIgnoreCase(httpRequest.getMethod())) {
            chain.doFilter(request, response);
            return;
        }

        String sessionId = readCookie(httpRequest, SESSION_COOKIE_NAME);
        UserDTO user = null;
        if (sessionId != null) {
            Optional<UserDTO> cached = SessionCache.get(sessionId);
            if (cached.isPresent()) {
                user = cached.get();
            } else {
                try {
                    user = RmiConnector.auth().validateSession(sessionId);
                    SessionCache.put(sessionId, user);
                } catch (Exception notAuthenticated) {
                    // missing/expired/revoked session, or the Server JVM is unreachable - treat as anonymous
                }
            }
        }

        httpRequest.setAttribute(ATTR_SESSION_ID, sessionId);
        httpRequest.setAttribute(ATTR_USER, user);

        if (requiresAuthentication(httpRequest) && user == null) {
            httpResponse.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Login required");
            return;
        }

        chain.doFilter(request, response);
    }

    private boolean requiresAuthentication(HttpServletRequest request) {
        // getRequestURI() includes the context path (e.g. "/MovieStreaming/api/movies"
        // if not deployed at root) - strip it so these checks work regardless of
        // what context path the app ends up deployed under.
        String path = request.getRequestURI().substring(request.getContextPath().length());
        String method = request.getMethod();

        if (path.startsWith("/api/auth/")) {
            return false; // login/register/logout/me all manage their own auth state
        }
        if (path.startsWith("/api/movies") && "GET".equalsIgnoreCase(method)) {
            return false; // catalog browsing is public
        }
        if (path.equals("/api/plans") && "GET".equalsIgnoreCase(method)) {
            return false; // pricing is public
        }
        if (path.equals("/api/subscriptions/payment-instructions")) {
            return false; // the admin's UPI details are public
        }
        if (path.startsWith("/api/streaming/variants/") && "GET".equalsIgnoreCase(method)) {
            return false; // whether a movie is ready to stream is public; playback itself still requires login
        }
        return true; // movie mutations, admin plan management, and anything subscription/payment-request specific
    }

    private String readCookie(HttpServletRequest request, String name) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return null;
        }
        for (Cookie cookie : cookies) {
            if (name.equals(cookie.getName())) {
                return cookie.getValue();
            }
        }
        return null;
    }
}
