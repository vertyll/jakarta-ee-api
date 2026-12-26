package com.vertyll.jakartaeeapi.legal;

import java.io.ByteArrayInputStream;
import java.io.InputStream;

import jakarta.servlet.ServletContext;
import jakarta.ws.rs.NotFoundException;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class LegalResourceTest {
    private final ServletContext application = mock(ServletContext.class);
    private final LegalResource legal = new LegalResource();

    @Test
    void aPageIsReadFromTheApplication() {
        InputStream terms = new ByteArrayInputStream(new byte[0]);
        when(application.getResourceAsStream("/WEB-INF/legal/terms.html")).thenReturn(terms);

        assertThat(legal.page("terms", application)).isSameAs(terms);
    }

    @Test
    void aPageTheApplicationLacksIsNotFound() {
        assertThatThrownBy(() -> legal.page("privacy", application)).isInstanceOf(NotFoundException.class);
    }
}
