package com.vertyll.jakartaeeapi.legal;

import java.io.InputStream;

import jakarta.annotation.security.PermitAll;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.servlet.ServletContext;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;

/** The legal pages. The API takes every path from the root, so the container serves no static file itself. */
@ApplicationScoped
@PermitAll
@Path("/legal")
public class LegalResource {

    @GET
    @Path("/{page: terms|privacy}.html")
    @Produces("text/html; charset=UTF-8")
    public InputStream page(@PathParam("page") String page, @Context ServletContext application) {
        InputStream file = application.getResourceAsStream("/WEB-INF/legal/" + page + ".html");
        if (file == null) {
            throw new NotFoundException();
        }
        return file;
    }
}
