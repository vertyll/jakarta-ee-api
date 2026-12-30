package com.vertyll.jakartaeeapi.common.problem;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import jakarta.ws.rs.core.Response;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ProblemDetailTest {
    @Test
    void theTypeIsTheAddressOfTheDescriptionAndTheTitleItsHeading() {
        ProblemDetail problem = Problems.of(Response.Status.BAD_REQUEST, CommonError.VALIDATION_FAILED, List.of());

        assertThat(problem.type())
            .isEqualTo("https://github.com/vertyll/jakarta-ee-api/blob/main/docs/problems.md#validation-failed");
        assertThat(problem.title()).isEqualTo("Validation failed");
        assertThat(problem.status()).isEqualTo(400);
        assertThat(problem.code()).isEqualTo("errors.validation.failed");
        assertThat(problem.args()).isNull();
        assertThat(problem.errors()).isNull();
    }

    @Test
    void whatTheStatusSaysHasNoTypeOfItsOwn() {
        List<ProblemDetail> problems = List.of(
            Problems.of(Response.Status.FORBIDDEN, CommonError.ACCESS_DENIED, List.of()),
            Problems.ofStatus(Response.Status.FORBIDDEN)
        );

        assertThat(problems).extracting(ProblemDetail::type).containsOnly("about:blank");
        assertThat(problems).extracting(ProblemDetail::title).containsOnly("Forbidden");
        assertThat(problems).extracting(ProblemDetail::code)
            .containsExactly("errors.auth.accessDenied", "errors.status.403");
    }

    @Test
    void theErrorsOfFieldsLeaveTheRestAsItWas() {
        ProblemDetail problem =
                Problems.of(Response.Status.BAD_REQUEST, CommonError.VALIDATION_FAILED, List.of("value"))
                    .withErrors(Map.of("email", List.of("errors.email")));

        assertThat(problem.args()).containsExactly("value");
        assertThat(problem.errors()).containsOnlyKeys("email");
    }

    @Test
    void aLaterChangeToTheCallersListDoesNotReachTheProblem() {
        List<Object> arguments = new ArrayList<>(List.of("value"));
        ProblemDetail problem = Problems.of(Response.Status.BAD_REQUEST, CommonError.VALIDATION_FAILED, arguments);

        arguments.add("later");

        assertThat(problem.args()).containsExactly("value");
    }

    @Test
    void theResponseCarriesTheProblemAsProblemJson() {
        ProblemDetail problem = Problems.of(Response.Status.CONFLICT, CommonError.VALIDATION_FAILED, List.of());

        try (Response response = Problems.response(problem)) {
            assertThat(response.getStatus()).isEqualTo(409);
            assertThat(response.getMediaType()).hasToString(ProblemDetail.MEDIA_TYPE);
            assertThat(response.getEntity()).isEqualTo(problem);
        }
    }
}
