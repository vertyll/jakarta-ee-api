package com.vertyll.jakartaeeapi.common.problem;

import java.util.List;
import java.util.Map;

import org.jspecify.annotations.Nullable;

/**
 * An RFC 9457 problem document. It has no {@code detail}, as the client renders the text of {@code code}, and no {@code
 * instance}, as {@code X-Flow-ID} names the request.
 */
public record ProblemDetail(
    String type,
    String title,
    int status,
    String code,
    @Nullable List<Object> args,
    @Nullable Map<String, List<String>> errors
) {

    public static final String MEDIA_TYPE = "application/problem+json";

    public ProblemDetail {
        args = args == null || args.isEmpty() ? null : List.copyOf(args);
        errors = errors == null ? null : Map.copyOf(errors);
    }

    public ProblemDetail withErrors(Map<String, List<String>> newErrors) {
        return new ProblemDetail(type, title, status, code, args, newErrors);
    }
}
