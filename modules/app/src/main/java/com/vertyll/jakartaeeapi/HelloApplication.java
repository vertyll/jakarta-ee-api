package com.vertyll.jakartaeeapi;

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;

import org.eclipse.microprofile.openapi.annotations.Components;
import org.eclipse.microprofile.openapi.annotations.OpenAPIDefinition;
import org.eclipse.microprofile.openapi.annotations.enums.SecuritySchemeType;
import org.eclipse.microprofile.openapi.annotations.extensions.Extension;
import org.eclipse.microprofile.openapi.annotations.info.Contact;
import org.eclipse.microprofile.openapi.annotations.info.Info;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.security.SecurityScheme;

import com.vertyll.jakartaeeapi.common.problem.ProblemDetail;

/**
 * The application, and what the description of the API says of the API itself. Its {@code x-api-id} is never changed,
 * and never copied to another API.
 */
@OpenAPIDefinition(
    info = @Info(
        title = "Jakarta EE API",
        description = "Signing in through Keycloak, and the account of the signed-in person",
        version = "1.0.0",
        contact = @Contact(name = "Vertyll", url = "https://github.com/vertyll/jakarta-ee-api"),
        extensions = {
            @Extension(name = "x-api-id", value = "bf3db083-a793-4544-8377-d8a0f8600db9"),
            @Extension(name = "x-audience", value = "component-internal")
        }
    ),
    components = @Components(
        securitySchemes = @SecurityScheme(
            securitySchemeName = "bearerAuth",
            type = SecuritySchemeType.HTTP,
            scheme = "bearer",
            bearerFormat = "JWT",
            description = "An access token of Keycloak; the browser is signed in by its session cookie instead"
        ),
        responses = @APIResponse(
            name = "Refusal",
            description = "The request was refused.",
            content = @Content(
                mediaType = ProblemDetail.MEDIA_TYPE,
                schema = @Schema(implementation = ProblemDetail.class)
            )
        )
    )
)
@ApplicationPath("/")
public class HelloApplication extends Application {
}
