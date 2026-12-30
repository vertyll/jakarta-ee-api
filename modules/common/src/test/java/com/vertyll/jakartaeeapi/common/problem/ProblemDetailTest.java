package com.vertyll.jakartaeeapi.common.problem;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import jakarta.ws.rs.core.Response;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

class ProblemDetailTest {
    @Test
    void theTypeIsTheAddressOfTheDescriptionAndTheTitleItsHeading() {
        ProblemDetail problem = Problems.of(Response.Status.FORBIDDEN, "errors.auth.csrfTokenInvalid", List.of());

        assertThat(problem.type())
            .isEqualTo("https://github.com/vertyll/jakarta-ee-api/blob/main/docs/problems.md#auth-csrf-token-invalid");
        assertThat(problem.title()).isEqualTo("Auth csrf token invalid");
        assertThat(problem.status()).isEqualTo(403);
        assertThat(problem.code()).isEqualTo("errors.auth.csrfTokenInvalid");
        assertThat(problem.args()).isNull();
        assertThat(problem.errors()).isNull();
    }

    @ParameterizedTest
    @ValueSource(
        strings = {
            Problems.ACCESS_DENIED,
            Problems.STATUS_PREFIX + "403"
        }
    )
    void whatTheStatusSaysHasNoTypeOfItsOwn(String code) {
        ProblemDetail problem = Problems.of(Response.Status.FORBIDDEN, code, List.of());

        assertThat(problem.type()).isEqualTo("about:blank");
        assertThat(problem.title()).isEqualTo("Forbidden");
    }

    @Test
    void theErrorsOfFieldsLeaveTheRestAsItWas() {
        ProblemDetail problem = Problems.of(Response.Status.BAD_REQUEST, "errors.bad", List.of("value"))
            .withErrors(Map.of("email", List.of("errors.email")));

        assertThat(problem.args()).containsExactly("value");
        assertThat(problem.errors()).containsOnlyKeys("email");
    }

    @Test
    void aLaterChangeToTheCallersListDoesNotReachTheProblem() {
        List<Object> arguments = new ArrayList<>(List.of("value"));
        ProblemDetail problem = Problems.of(Response.Status.BAD_REQUEST, "errors.bad", arguments);

        arguments.add("later");

        assertThat(problem.args()).containsExactly("value");
    }

    @Test
    void theResponseCarriesTheProblemAsProblemJson() {
        ProblemDetail problem = Problems.of(Response.Status.CONFLICT, "errors.bad", List.of());

        try (Response response = Problems.response(problem)) {
            assertThat(response.getStatus()).isEqualTo(409);
            assertThat(response.getMediaType()).hasToString(ProblemDetail.MEDIA_TYPE);
            assertThat(response.getEntity()).isEqualTo(problem);
        }
    }
}
