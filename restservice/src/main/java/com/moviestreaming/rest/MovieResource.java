package com.moviestreaming.rest;

import com.moviestreaming.common.api.IServerRemote;
import com.moviestreaming.common.api.MovieDTO;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.List;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.QueryParam;
//import jakarta.ws.rs.ApplicationPath;
//import jakarta.ws.rs.core.Application;

@Path("/movies")
@Produces(MediaType.APPLICATION_JSON)
public  class MovieResource {
	private final IServerRemote server;

	public MovieResource() {
		this.server = lookupServer();
	}

	private IServerRemote lookupServer() {

		try {
			Registry registry = LocateRegistry.getRegistry("localhost", 1099);

			return (IServerRemote) registry.lookup("MovieServer");

		} catch (Exception e) {
			throw new RuntimeException("Unable to connect to Movie Server", e);
		}
	}

	@GET
	public List<MovieDTO> getMovies() {

		try {
			return server.getAllMovies();

		} catch (Exception e) {
			throw new RuntimeException("Failed to retrieve movies", e);
		}
	}

	@GET
	@Path("/{id}")
	public MovieDTO getMovie(@PathParam("id") int id) {

		try {
			return server.getMovieById(id);

		} catch (Exception e) {
			throw new RuntimeException("Failed to retrieve movie", e);
		}
	}

	@GET
	@Path("/search")
	public List<MovieDTO> searchMovies(@QueryParam("title") String title) {

		try {
			return server.searchMovies(title);
			

		} catch (Exception e) {
			throw new RuntimeException("Failed to search movies", e);
		}
	}

	@POST
	@Consumes(MediaType.APPLICATION_JSON)
	public void addMovie(MovieDTO movie) {

		try {
			server.addMovie(movie);

		} catch (Exception e) {
			throw new RuntimeException("Failed to add movie", e);
		}
	}

	@DELETE
	@Path("/{id}")
	public boolean deleteMovie(@PathParam("id") int id) {

		try {
			return server.deleteMovie(id);

		} catch (Exception e) {
			throw new RuntimeException("Failed to delete movie", e);
		}
	}
}
