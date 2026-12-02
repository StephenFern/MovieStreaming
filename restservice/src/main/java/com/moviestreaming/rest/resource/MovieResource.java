package com.moviestreaming.rest.resource;

import com.moviestreaming.common.api.MovieDTO;
import com.moviestreaming.common.exceptions.UnauthorizedException;
import com.moviestreaming.rest.client.RmiConnector;
import com.moviestreaming.rest.filter.SessionAuthFilter;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;

import java.rmi.RemoteException;
import java.util.List;

@Path("/movies")
@Produces(MediaType.APPLICATION_JSON)
public class MovieResource {

    @GET
    public List<MovieDTO> getMovies() throws RemoteException {
        return RmiConnector.server().getAllMovies();
    }

    @GET
    @Path("/{id}")
    public MovieDTO getMovie(@PathParam("id") int id) throws RemoteException {
        return RmiConnector.server().getMovieById(id);
    }

    @GET
    @Path("/search")
    public List<MovieDTO> searchMovies(@QueryParam("title") String title) throws RemoteException {
        return RmiConnector.server().searchMovies(title);
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public MovieDTO addMovie(@Context HttpServletRequest request, MovieDTO movie)
            throws RemoteException, UnauthorizedException {
        return RmiConnector.server().addMovie(sessionId(request), movie);
    }

    @DELETE
    @Path("/{id}")
    public boolean deleteMovie(@Context HttpServletRequest request, @PathParam("id") int id)
            throws RemoteException, UnauthorizedException {
        return RmiConnector.server().deleteMovie(sessionId(request), id);
    }

    private String sessionId(HttpServletRequest request) {
        return (String) request.getAttribute(SessionAuthFilter.ATTR_SESSION_ID);
    }
}
