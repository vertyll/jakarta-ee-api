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
import jakarta.ws.rs.core.MediaType;

import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.enums.SchemaType;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.security.SecurityRequirements;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

/** The legal pages. The API takes every path from the root, so the container serves no static file itself. */
@ApplicationScoped
@PermitAll
@Path("/legal")
@Tag(name = "Legal pages", description = "The terms and the privacy policy")
@APIResponse(responseCode = "default", ref = "Refusal")
public class LegalResource {

    @GET
    @Path("/{page: terms|privacy}.html")
    @Produces("text/html; charset=UTF-8")
    @Operation(summary = "Get a legal page")
    @SecurityRequirements
    @APIResponse(
        responseCode = "200",
        description = "The page.",
        content = @Content(mediaType = MediaType.TEXT_HTML, schema = @Schema(type = SchemaType.STRING))
    )
    public InputStream page(@PathParam("page") String page, @Context ServletContext application) {
        InputStream file = application.getResourceAsStream("/WEB-INF/legal/" + page + ".html");
        if (file == null) {
            throw new NotFoundException();
        }
        return file;
    }
}
