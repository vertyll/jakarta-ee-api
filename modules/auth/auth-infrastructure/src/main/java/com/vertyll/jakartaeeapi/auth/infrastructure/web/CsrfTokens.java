package com.vertyll.jakartaeeapi.auth.infrastructure.web;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Set;

import org.jspecify.annotations.Nullable;

/**
 * The CSRF token of a signed-in browser: a random value kept in its HTTP session, handed to its scripts in the {@value
 * #COOKIE} cookie, and expected back in the {@value #HEADER} header on every unsafe request the session authorizes.
 * Another site can make the browser send the cookie, but cannot read it to copy it into the header.
 */
public final class CsrfTokens {
    public static final String COOKIE = "XSRF-TOKEN";
    public static final String HEADER = "X-XSRF-TOKEN";

    /** The safe methods of RFC 9110, 9.2.1 a resource answers, which change nothing and so need no token. */
    private static final Set<String> SAFE_METHODS = Set.of("GET", "HEAD", "OPTIONS");
    private static final int TOKEN_BYTES = 32;
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final Base64.Encoder ENCODER = Base64.getUrlEncoder().withoutPadding();

    private CsrfTokens() {
    }

    public static String generate() {
        byte[] token = new byte[TOKEN_BYTES];
        RANDOM.nextBytes(token);
        return ENCODER.encodeToString(token);
    }

    public static boolean requiredFor(String method) {
        return !SAFE_METHODS.contains(method);
    }

    /** Compares in constant time, so the time an answer takes tells nothing of how much of the token was right. */
    public static boolean matches(String expected, @Nullable String sent) {
        return sent != null && MessageDigest
            .isEqual(expected.getBytes(StandardCharsets.UTF_8), sent.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * The {@code Set-Cookie} value that hands the token to the application's scripts: not {@code HttpOnly}, so they can
     * read it, and otherwise like the session cookie, {@code SameSite=Lax}, on the application's path and {@code
     * Secure} whenever the session cookie is.
     */
    public static String cookie(String token, String path, boolean secure) {
        return header(token, path, secure, "");
    }

    public static String expired(String path, boolean secure) {
        return header("", path, secure, "; Max-Age=0");
    }

    // Written by hand rather than as a NewCookie, which always carries the obsolete Version=1: Liberty then writes the
    // cookie of a redirect in RFC 2109's form, with Path="/" in quotes, which a browser reads as no path at all.
    private static String header(String value, String path, boolean secure, String lifetime) {
        return COOKIE + "=" + value + "; Path=" + path + lifetime + (secure ? "; Secure" : "") + "; SameSite=Lax";
    }
}
