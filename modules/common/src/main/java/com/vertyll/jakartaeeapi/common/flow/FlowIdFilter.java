package com.vertyll.jakartaeeapi.common.flow;

import java.io.IOException;
import java.util.UUID;
import java.util.regex.Pattern;

import jakarta.servlet.DispatcherType;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.jspecify.annotations.Nullable;
import org.slf4j.MDC;

/**
 * Has a request handled under its flow id, taken from the {@code X-Flow-ID} header or made here: every line logged for
 * the request has it, and the response returns it, so whoever reports a fault can say which request it was. A servlet
 * filter runs before every JAX-RS one, so that what they log and refuse has the id too.
 */
@WebFilter(
    urlPatterns = "/*",
    asyncSupported = true,
    dispatcherTypes = {
        DispatcherType.REQUEST,
        DispatcherType.ASYNC,
        DispatcherType.ERROR
    }
)
public class FlowIdFilter extends HttpFilter {

    static final String HEADER = "X-Flow-ID";

    /** The key of the logging context the id stands under, which {@code logback.xml} prints. */
    static final String LOG_KEY = "flow_id";

    private static final long serialVersionUID = 1L;

    /** What is taken from a caller; anything else, such as a line break, could forge a line of the log. */
    private static final Pattern FORM = Pattern.compile("[a-zA-Z0-9/+_=-]{1,128}");

    @Override
    protected void doFilter(
        HttpServletRequest request,
        HttpServletResponse response,
        FilterChain chain
    ) throws IOException, ServletException {
        String given = response.getHeader(HEADER);
        String flowId = given == null ? flowIdOf(request.getHeader(HEADER)) : given;
        response.setHeader(HEADER, flowId);
        MDC.put(LOG_KEY, flowId);
        try {
            chain.doFilter(request, response);
        } finally {
            MDC.remove(LOG_KEY);
        }
    }

    private static String flowIdOf(@Nullable String received) {
        return received != null && FORM.matcher(received).matches() ? received : UUID.randomUUID().toString();
    }
}
