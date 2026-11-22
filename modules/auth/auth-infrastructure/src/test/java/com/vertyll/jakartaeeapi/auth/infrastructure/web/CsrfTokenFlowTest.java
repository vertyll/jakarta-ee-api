package com.vertyll.jakartaeeapi.auth.infrastructure.web;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Objects;

import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.NewCookie;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.vertyll.jakartaeeapi.auth.application.port.inbound.SessionUseCase;
import com.vertyll.jakartaeeapi.auth.application.port.inbound.TokenAuthenticationUseCase;
import com.vertyll.jakartaeeapi.auth.domain.AuthSession;
import com.vertyll.jakartaeeapi.auth.domain.Identity;
import com.vertyll.jakartaeeapi.auth.domain.SignInTransaction;
import com.vertyll.jakartaeeapi.auth.infrastructure.keycloak.AuthSettings;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * The CSRF token after a sign-in, as the browser's scripts see it: handed over in a cookie by the callback and the
 * session, sent back in a header with every change, and replaced by the next sign-in.
 */
class CsrfTokenFlowTest {
    private static final Instant NOW = Instant.parse("2026-11-22T12:00:00Z");
    private static final AuthSettings SETTINGS = new AuthSettings(
        "http://keycloak.test/realms/app",
        "app",
        "secret",
        "app",
        "http://app.test/api/auth/callback",
        "http://app.test/"
    );
    private static final Identity IDENTITY = new Identity("subject", "ada@example.test", "ada", List.of("USER"));
    private static final AuthSession SESSION = new AuthSession(IDENTITY, "access", "refresh", NOW.plusSeconds(300));

    private final SessionUseCase sessions = mock(SessionUseCase.class);
    private final TokenAuthenticationUseCase tokens = mock(TokenAuthenticationUseCase.class);
    private final AuthResource resource = new AuthResource(sessions, SETTINGS);
    private final BrowserRequests browser = new BrowserRequests();
    private final AuthenticationFilter filter =
            new AuthenticationFilter(tokens, sessions, Clock.fixed(NOW, ZoneOffset.UTC), browser.request());

    @BeforeEach
    void keycloak() {
        when(sessions.signIn(any(), any())).thenReturn(SESSION);
        when(tokens.authenticate("access")).thenReturn(IDENTITY);
    }

    @Test
    void theSignInHandsTheScriptsTheTokenInACookieTheyCanRead() {
        NewCookie cookie = signIn();

        assertThat(cookie.getName()).isEqualTo("XSRF-TOKEN");
        assertThat(cookie.getValue()).isEqualTo(BrowserSessions.csrfToken(browser.request()).orElseThrow());
        assertThat(cookie.isHttpOnly()).isFalse();
        assertThat(cookie.isSecure()).isTrue();
        assertThat(cookie.getPath()).isEqualTo("/");
        assertThat(cookie.getDomain()).isNull();
        assertThat(cookie.getSameSite()).isEqualTo(NewCookie.SameSite.LAX);
    }

    @Test
    void withoutTlsTheCookieIsNotSecureAsTheSessionCookieIsNot() {
        browser.withoutTls();

        assertThat(signIn().isSecure()).isFalse();
    }

    @Test
    void aChangeSendingTheCookiesTokenInTheHeaderIsMadeAsTheSignedInPerson() {
        String csrfToken = signIn().getValue();

        ContainerRequestContext change = change(csrfToken);
        filter.filter(change);

        verify(change, never()).abortWith(any());
        verify(change).setSecurityContext(any());
    }

    @Test
    void aChangeWithoutTheHeaderIsForbiddenThoughTheBrowserSentItsCookies() {
        signIn();

        ContainerRequestContext change = change(null);
        filter.filter(change);

        assertThat(refusal(change)).isEqualTo(403);
        verify(change, never()).setSecurityContext(any());
    }

    @Test
    void aTokenPlantedFromAnotherSiteIsNotTheSessionsAndIsForbidden() {
        signIn();

        ContainerRequestContext change = change(CsrfTokens.generate());
        filter.filter(change);

        assertThat(refusal(change)).isEqualTo(403);
    }

    @Test
    void signingInAgainReplacesTheTokenAndTheOldOneNoLongerWorks() {
        String before = signIn().getValue();
        String after = signIn().getValue();

        ContainerRequestContext change = change(before);
        filter.filter(change);

        assertThat(after).isNotEqualTo(before);
        assertThat(refusal(change)).isEqualTo(403);
    }

    @Test
    void theSessionHandsTheSameTokenAgainToAPageThatLostIt() {
        String csrfToken = signIn().getValue();

        try (Response response = resource.session(browser.request())) {
            assertThat(csrfCookie(response).getValue()).isEqualTo(csrfToken);
        }
    }

    @Test
    void noSessionNoToken() {
        try (Response response = resource.session(browser.request())) {
            assertThat(response.getStatus()).isEqualTo(204);
            assertThat(response.getCookies()).doesNotContainKey(CsrfTokens.COOKIE);
        }
    }

    @Test
    void signingOutRemovesTheCookie() {
        signIn();
        when(browser.request().getMethod()).thenReturn("POST");
        HttpHeaders headers = mock(HttpHeaders.class);

        try (Response response = resource.logout(browser.request(), headers)) {
            NewCookie removed = csrfCookie(response);
            assertThat(removed.getValue()).isEmpty();
            assertThat(removed.getMaxAge()).isZero();
            assertThat(removed.getPath()).isEqualTo("/");
        }
        assertThat(BrowserSessions.csrfToken(browser.request())).isEmpty();
    }

    private NewCookie signIn() {
        SignInTransaction transaction = BrowserSessions.begin(browser.request());
        try (Response response = resource.callback("code", transaction.state(), null, browser.request())) {
            assertThat(response.getStatus()).isEqualTo(303);
            return csrfCookie(response);
        }
    }

    private static NewCookie csrfCookie(Response response) {
        return Objects.requireNonNull(response.getCookies().get(CsrfTokens.COOKIE), CsrfTokens.COOKIE);
    }

    private static ContainerRequestContext change(@Nullable String csrfToken) {
        ContainerRequestContext context = mock(ContainerRequestContext.class);
        UriInfo uriInfo = mock(UriInfo.class);
        when(uriInfo.getPath()).thenReturn("/auth/logout");
        when(context.getUriInfo()).thenReturn(uriInfo);
        when(context.getMethod()).thenReturn("POST");
        when(context.getHeaderString(FetchMetadata.FETCH_SITE_HEADER)).thenReturn("same-origin");
        when(context.getHeaderString(CsrfTokens.HEADER)).thenReturn(csrfToken);
        return context;
    }

    private static int refusal(ContainerRequestContext context) {
        ArgumentCaptor<Response> response = ArgumentCaptor.forClass(Response.class);
        verify(context).abortWith(response.capture());
        try (Response refused = response.getValue()) {
            return refused.getStatus();
        }
    }
}
