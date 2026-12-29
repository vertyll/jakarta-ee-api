package com.vertyll.jakartaeeapi.health;

import java.util.Map;

import jakarta.annotation.security.PermitAll;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.enums.SchemaType;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.security.SecurityRequirements;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

@ApplicationScoped
@PermitAll
@Path("/health")
@Tag(name = "Health", description = "Whether the application runs")
@APIResponse(responseCode = "default", ref = "Refusal")
public class HealthResource {

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Get whether the application runs")
    @SecurityRequirements
    @APIResponse(
        responseCode = "200",
        description = "It runs.",
        content = @Content(schema = @Schema(type = SchemaType.OBJECT, additionalProperties = String.class))
    )
    public Map<String, String> health() {
        return Map.of("status", "UP");
    }
}
