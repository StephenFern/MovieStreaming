package com.moviestreaming.rest.resource;

import com.moviestreaming.common.api.PlaybackRequestDTO;
import com.moviestreaming.common.api.PlaybackResponseDTO;
import com.moviestreaming.common.api.PlaybackSessionResponseDTO;
import com.moviestreaming.common.api.StreamVariantDTO;
import com.moviestreaming.common.exceptions.UnauthorizedException;
import com.moviestreaming.rest.client.RmiConnector;
import com.moviestreaming.rest.filter.SessionAuthFilter;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;

import java.rmi.RemoteException;
import java.util.List;

@Path("/streaming")
@Produces(MediaType.APPLICATION_JSON)
public class StreamingResource {

    @POST
    @Path("/play/{movieId}")
    public PlaybackResponseDTO play(@Context HttpServletRequest request, @PathParam("movieId") int movieId)
            throws RemoteException, UnauthorizedException {
        String sessionId = (String) request.getAttribute(SessionAuthFilter.ATTR_SESSION_ID);
        return RmiConnector.streaming().startPlayback(new PlaybackRequestDTO(sessionId, movieId));
    }

    @POST
    @Path("/stop/{playbackSessionId}")
    public void stop(@PathParam("playbackSessionId") String playbackSessionId) throws RemoteException {
        RmiConnector.streaming().stopPlayback(playbackSessionId);
    }

    @GET
    @Path("/session/{playbackSessionId}")
    public PlaybackSessionResponseDTO getSession(@PathParam("playbackSessionId") String playbackSessionId)
            throws RemoteException {
        return RmiConnector.streaming().getPlaybackSession(playbackSessionId);
    }

    @GET
    @Path("/variants/{movieId}")
    public List<StreamVariantDTO> listReadyVariants(@PathParam("movieId") int movieId) throws RemoteException {
        return RmiConnector.media().listReadyVariants(movieId);
    }
}
