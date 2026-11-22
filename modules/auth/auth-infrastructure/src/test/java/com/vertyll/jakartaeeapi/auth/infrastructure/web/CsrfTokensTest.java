package com.vertyll.jakartaeeapi.auth.infrastructure.web;

import java.util.Base64;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

class CsrfTokensTest {
    private static final String TOKEN = "dGhlLXNlc3Npb25zLWNzcmYtdG9rZW4tMzItYnl0ZXM";

    @Test
    void aTokenIsThirtyTwoRandomBytesSafeInACookieAndAHeader() {
        String token = CsrfTokens.generate();

        assertThat(token).matches("[A-Za-z0-9_-]{43}");
        assertThat(Base64.getUrlDecoder().decode(token)).hasSize(32);
        assertThat(CsrfTokens.generate()).isNotEqualTo(token);
    }

    @ParameterizedTest
    @ValueSource(
        strings = {
            "POST",
            "PUT",
            "PATCH",
            "DELETE"
        }
    )
    void everyUnsafeMethodNeedsTheToken(String method) {
        assertThat(CsrfTokens.requiredFor(method)).isTrue();
    }

    @ParameterizedTest
    @ValueSource(
        strings = {
            "GET",
            "HEAD",
            "OPTIONS"
        }
    )
    void aSafeMethodNeedsNone(String method) {
        assertThat(CsrfTokens.requiredFor(method)).isFalse();
    }

    @Test
    void onlyTheSameTokenMatches() {
        assertThat(CsrfTokens.matches(TOKEN, TOKEN)).isTrue();
        assertThat(CsrfTokens.matches(TOKEN, null)).isFalse();
        assertThat(CsrfTokens.matches(TOKEN, "")).isFalse();
        assertThat(CsrfTokens.matches(TOKEN, CsrfTokens.generate())).isFalse();
    }

    // MessageDigest.isEqual compares every byte whatever it finds, so a token right but for its end, a prefix of it or
    // one longer than it is refused like any other, and in the same time.
    @ParameterizedTest
    @ValueSource(
        strings = {
            "dGhlLXNlc3Npb25zLWNzcmYtdG9rZW4tMzItYnl0ZX0",
            "dGhlLXNlc3Npb25zLWNzcmYtdG9rZW4tMzItYnl0ZX",
            "dGhlLXNlc3Npb25zLWNzcmYtdG9rZW4tMzItYnl0ZXNz",
            "DGHLLXNLC3NPB25ZLWNZCMYTDG9RZW4TMZITYNL0ZXM"
        }
    )
    void aTokenAlmostRightIsRefused(String sent) {
        assertThat(CsrfTokens.matches(TOKEN, sent)).isFalse();
    }

    @Test
    void theCookieIsReadableByScriptsAndOtherwiseLikeTheSessionCookie() {
        assertThat(CsrfTokens.cookie(TOKEN, "/", true))
            .isEqualTo("XSRF-TOKEN=" + TOKEN + "; Path=/; Secure; SameSite=Lax");
    }

    @Test
    void withoutTlsTheCookieIsNotSecure() {
        assertThat(CsrfTokens.cookie(TOKEN, "/", false)).isEqualTo("XSRF-TOKEN=" + TOKEN + "; Path=/; SameSite=Lax");
    }

    @Test
    void theExpiredCookieRemovesTheTokenFromTheSamePath() {
        assertThat(CsrfTokens.expired("/app", true))
            .isEqualTo("XSRF-TOKEN=; Path=/app; Max-Age=0; Secure; SameSite=Lax");
    }
}
