package com.vertyll.jakartaeeapi.common.problem;

import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

import jakarta.ws.rs.core.Response;

import com.vertyll.jakartaeeapi.common.exception.ErrorCode;

/**
 * Builds the RFC 9457 problem documents. {@code type} is the address of the problem's description in {@code
 * docs/problems.md} and {@code title} its heading, both made from the message key; a problem that says no more than its
 * status has the type {@code about:blank}.
 */
public final class Problems {
    private static final String STATUS_PREFIX = "errors.status.";

    private static final String BLANK = "about:blank";
    private static final String DESCRIPTIONS = "https://github.com/vertyll/jakarta-ee-api/blob/main/docs/problems.md#";
    private static final String CATALOG = "errors.";
    private static final Pattern WORD_BOUNDARY = Pattern.compile("\\.|(?<=[a-z0-9])(?=[A-Z])");

    private Problems() {
    }

    public static ProblemDetail of(Response.StatusType status, ErrorCode errorCode, List<Object> args) {
        if (errorCode instanceof CommonError common && common.isOfStatus()) {
            return ofStatus(status, common.key());
        }
        String title = titleOf(errorCode);
        String type = DESCRIPTIONS + title.toLowerCase(Locale.ROOT).replace(' ', '-');
        return new ProblemDetail(type, title, status.getStatusCode(), errorCode.key(), args, null);
    }

    /** The problem that says no more than its status. */
    public static ProblemDetail ofStatus(Response.StatusType status) {
        return ofStatus(status, STATUS_PREFIX + status.getStatusCode());
    }

    private static ProblemDetail ofStatus(Response.StatusType status, String code) {
        return new ProblemDetail(BLANK, status.getReasonPhrase(), status.getStatusCode(), code, null, null);
    }

    /** {@code Auth session expired} of {@code errors.auth.sessionExpired}. */
    public static String titleOf(ErrorCode errorCode) {
        String key = errorCode.key().substring(CATALOG.length());
        String words = WORD_BOUNDARY.matcher(key).replaceAll(" ").toLowerCase(Locale.ROOT);
        return words.substring(0, 1).toUpperCase(Locale.ROOT) + words.substring(1);
    }

    public static Response response(ProblemDetail problem) {
        return Response.status(problem.status()).type(ProblemDetail.MEDIA_TYPE).entity(problem).build();
    }
}
