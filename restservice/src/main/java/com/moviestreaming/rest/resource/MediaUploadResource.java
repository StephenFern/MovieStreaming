package com.moviestreaming.rest.resource;

import com.moviestreaming.common.api.MediaJobDTO;
import com.moviestreaming.common.exceptions.UnauthorizedException;
import com.moviestreaming.rest.client.RmiConnector;
import com.moviestreaming.rest.filter.SessionAuthFilter;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import org.glassfish.jersey.media.multipart.FormDataContentDisposition;
import org.glassfish.jersey.media.multipart.FormDataParam;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.rmi.RemoteException;

/**
 * Receives the admin's video upload directly, since there's no object
 * storage to hand back a presigned URL for (named deviation in the
 * architecture plan). Writes to a private uploads/ directory - never the
 * public media origin - then hands the Server JVM a source path to create
 * the media job from. This is the one place Tomcat touches a filesystem;
 * it still never touches the database.
 */
@Path("/admin/movies")
@Produces(MediaType.APPLICATION_JSON)
public class MediaUploadResource {

    private static final java.nio.file.Path UPLOAD_ROOT = Paths.get("uploads");

    @POST
    @Path("/{movieId}/upload")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    public MediaJobDTO upload(@Context HttpServletRequest request, @PathParam("movieId") int movieId,
            @FormDataParam("file") InputStream fileStream,
            @FormDataParam("file") FormDataContentDisposition fileDetail)
            throws RemoteException, UnauthorizedException, IOException {
        java.nio.file.Path movieDir = UPLOAD_ROOT.resolve(String.valueOf(movieId));
        Files.createDirectories(movieDir);

        java.nio.file.Path destination = movieDir.resolve(fileDetail.getFileName());
        Files.copy(fileStream, destination, StandardCopyOption.REPLACE_EXISTING);

        String sessionId = (String) request.getAttribute(SessionAuthFilter.ATTR_SESSION_ID);
        return RmiConnector.media().createMediaJob(sessionId, movieId, destination.toAbsolutePath().toString());
    }
}
