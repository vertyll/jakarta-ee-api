package com.vertyll.jakartaeeapi.common.problem;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

import jakarta.ws.rs.core.Response;

/**
 * Builds the RFC 9457 problem documents. {@code type} is the address of the problem's description in {@code
 * docs/problems.md} and {@code title} its heading, both made from the message key; a problem that says no more than its
 * status has the type {@code about:blank}.
 */
public final class Problems {
    public static final String AUTHENTICATION_REQUIRED = "errors.auth.authenticationRequired";
    public static final String ACCESS_DENIED = "errors.auth.accessDenied";
    public static final String UNEXPECTED = "errors.unexpected";
    public static final String STATUS_PREFIX = "errors.status.";

    private static final Set<String> CODES_OF_STATUSES = Set.of(AUTHENTICATION_REQUIRED, ACCESS_DENIED, UNEXPECTED);
    private static final String BLANK = "about:blank";
    private static final String DESCRIPTIONS = "https://github.com/vertyll/jakarta-ee-api/blob/main/docs/problems.md#";
    private static final String CATALOG = "errors.";
    private static final Pattern WORD_BOUNDARY = Pattern.compile("\\.|(?<=[a-z0-9])(?=[A-Z])");

    private Problems() {
    }

    public static ProblemDetail of(Response.StatusType status, String code, List<Object> args) {
        if (code.startsWith(STATUS_PREFIX) || CODES_OF_STATUSES.contains(code)) {
            return new ProblemDetail(BLANK, status.getReasonPhrase(), status.getStatusCode(), code, args, null);
        }
        String key = code.startsWith(CATALOG) ? code.substring(CATALOG.length()) : code;
        String words = WORD_BOUNDARY.matcher(key).replaceAll(" ").toLowerCase(Locale.ROOT);
        String title = words.substring(0, 1).toUpperCase(Locale.ROOT) + words.substring(1);
        String type = DESCRIPTIONS + words.replace(' ', '-');
        return new ProblemDetail(type, title, status.getStatusCode(), code, args, null);
    }

    public static Response response(ProblemDetail problem) {
        return Response.status(problem.status()).type(ProblemDetail.MEDIA_TYPE).entity(problem).build();
    }
}
