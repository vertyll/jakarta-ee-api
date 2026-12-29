package com.vertyll.jakartaeeapi.common.flow;

import java.io.IOException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FlowIdFilterTest {

    private final FlowIdFilter filter = new FlowIdFilter();

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private FilterChain chain;

    @Test
    void returnsTheIdItWasGiven() throws IOException, ServletException {
        when(request.getHeader(FlowIdFilter.HEADER)).thenReturn("GKY7oDhpSiKY_gAAAABZ_A");

        filter.doFilter(request, response, chain);

        verify(response).setHeader(FlowIdFilter.HEADER, "GKY7oDhpSiKY_gAAAABZ_A");
        verify(chain).doFilter(request, response);
    }

    @Test
    void makesAnIdWhereThereIsNone() throws IOException, ServletException {
        filter.doFilter(request, response, chain);

        assertThat(returnedId()).isNotBlank();
    }

    @ParameterizedTest
    @ValueSource(
        strings = {
            "",
            "a b",
            "a\nINFO forged"
        }
    )
    void replacesAnIdItCannotTake(String received) throws IOException, ServletException {
        when(request.getHeader(FlowIdFilter.HEADER)).thenReturn(received);

        filter.doFilter(request, response, chain);

        assertThat(returnedId()).isNotBlank().isNotEqualTo(received);
    }

    @Test
    void replacesAnIdThatIsTooLong() throws IOException, ServletException {
        String tooLong = "x".repeat(129);
        when(request.getHeader(FlowIdFilter.HEADER)).thenReturn(tooLong);

        filter.doFilter(request, response, chain);

        assertThat(returnedId()).isNotEqualTo(tooLong);
    }

    @Test
    void writesAnErrorPageUnderTheIdTheRequestHad() throws IOException, ServletException {
        when(response.getHeader(FlowIdFilter.HEADER)).thenReturn("first");

        filter.doFilter(request, response, chain);

        verify(response).setHeader(FlowIdFilter.HEADER, "first");
    }

    private String returnedId() {
        ArgumentCaptor<String> id = ArgumentCaptor.forClass(String.class);
        verify(response).setHeader(eq(FlowIdFilter.HEADER), id.capture());
        return id.getValue();
    }
}
