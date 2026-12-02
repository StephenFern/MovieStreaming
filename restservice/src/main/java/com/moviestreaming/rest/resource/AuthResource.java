package com.moviestreaming.rest.resource;

import com.moviestreaming.common.api.LoginResultDTO;
import com.moviestreaming.common.api.UserDTO;
import com.moviestreaming.common.exceptions.InvalidCredentialsException;
import com.moviestreaming.rest.cache.SessionCache;
import com.moviestreaming.rest.client.RmiConnector;
import com.moviestreaming.rest.filter.SessionAuthFilter;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.NewCookie;
import jakarta.ws.rs.core.Response;

import java.rmi.RemoteException;

@Path("/auth")
@Produces(MediaType.APPLICATION_JSON)
public class AuthResource {

    /** Must match AuthService.SESSION_TTL (seconds) - duplicated here since the cookie is a Tomcat-side concern. */
    private static final int SESSION_COOKIE_MAX_AGE = 2 * 60 * 60;

    @POST
    @Path("/register")
    @Consumes(MediaType.APPLICATION_JSON)
    public UserDTO register(CredentialsRequest body) throws RemoteException, InvalidCredentialsException {
        return RmiConnector.auth().register(body.getEmail(), body.getPassword());
    }

    @POST
    @Path("/login")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response login(CredentialsRequest body) throws RemoteException, InvalidCredentialsException {
        LoginResultDTO result = RmiConnector.auth().login(body.getEmail(), body.getPassword());

        NewCookie sessionCookie = new NewCookie.Builder(SessionAuthFilter.SESSION_COOKIE_NAME)
                .value(result.getSessionId())
                .path("/")
                .httpOnly(true)
                .sameSite(NewCookie.SameSite.LAX)
                .maxAge(SESSION_COOKIE_MAX_AGE)
                // .secure(true) - enable once served over HTTPS
                .build();

        return Response.ok(result.getUser()).cookie(sessionCookie).build();
    }

    @POST
    @Path("/logout")
    public Response logout(@Context HttpServletRequest request) throws RemoteException {
        String sessionId = (String) request.getAttribute(SessionAuthFilter.ATTR_SESSION_ID);
        if (sessionId != null) {
            RmiConnector.auth().logout(sessionId);
            SessionCache.invalidate(sessionId);
        }

        NewCookie expired = new NewCookie.Builder(SessionAuthFilter.SESSION_COOKIE_NAME)
                .value("")
                .path("/")
                .httpOnly(true)
                .sameSite(NewCookie.SameSite.LAX)
                .maxAge(0)
                .build();

        return Response.noContent().cookie(expired).build();
    }

    @GET
    @Path("/me")
    public Response me(@Context HttpServletRequest request) {
        UserDTO user = (UserDTO) request.getAttribute(SessionAuthFilter.ATTR_USER);
        if (user == null) {
            return Response.status(Response.Status.UNAUTHORIZED).build();
        }
        return Response.ok(user).build();
    }
}
