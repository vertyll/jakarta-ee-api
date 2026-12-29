package com.vertyll.jakartaeeapi.openapi;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.jboss.jandex.IndexView;
import org.jboss.jandex.Indexer;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.vertyll.jakartaeeapi.HelloApplication;
import com.vertyll.jakartaeeapi.auth.infrastructure.web.AuthResource;
import com.vertyll.jakartaeeapi.common.problem.ProblemDetail;
import com.vertyll.jakartaeeapi.health.HealthResource;
import com.vertyll.jakartaeeapi.legal.LegalResource;
import com.vertyll.jakartaeeapi.user.infrastructure.web.UserResource;
import com.vertyll.jakartaeeapi.user.infrastructure.web.UserResponse;

import io.smallrye.openapi.api.SmallRyeOpenAPI;

import static org.assertj.core.api.Assertions.assertThat;

/** Describes the API from the code, and leaves the description where the linter of CI reads it. */
final class ApiDescriptionTest {
    private static final Path DIRECTORY = Path.of("build", "openapi");

    private static String description = "";

    @BeforeAll
    static void describe() throws IOException {
        description = SmallRyeOpenAPI.builder().withIndex(index()).build().toJSON();
        Files.createDirectories(DIRECTORY);
        Files.writeString(DIRECTORY.resolve("openapi.json"), description);
    }

    @Test
    void hasEveryResource() {
        assertThat(description).contains(
            "\"/auth/authorize\"",
            "\"/auth/callback\"",
            "\"/auth/session\"",
            "\"/auth/logout\"",
            "\"/users/me\"",
            "\"/health\"",
            "\"/legal/{page}.html\""
        );
    }

    @Test
    void namesTheFieldsAsTheJsonDoes() {
        assertThat(description).contains("\"keycloak_id\"").doesNotContain("\"keycloakId\"");
    }

    private static IndexView index() throws IOException {
        Indexer indexer = new Indexer();
        for (Class<?> described : new Class<?>[] {
            HelloApplication.class,
            AuthResource.class,
            AuthResource.SessionResponse.class,
            AuthResource.SessionResponse.User.class,
            UserResource.class,
            UserResponse.class,
            HealthResource.class,
            LegalResource.class,
            ProblemDetail.class
        }) {
            indexer.indexClass(described);
        }
        return indexer.complete();
    }
}
