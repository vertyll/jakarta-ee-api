package com.vertyll.jakartaeeapi.auth.infrastructure.web;

import java.util.Optional;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import com.vertyll.jakartaeeapi.auth.domain.AuthSession;
import com.vertyll.jakartaeeapi.auth.domain.Pkce;
import com.vertyll.jakartaeeapi.auth.domain.SignInTransaction;

/**
 * What a browser's HTTP session holds: the sign-in in progress, then the signed-in session and the CSRF token bound to
 * it.
 */
public final class BrowserSessions {
    private static final String TRANSACTION = BrowserSessions.class.getName() + ".transaction";
    private static final String SESSION = BrowserSessions.class.getName() + ".session";
    private static final String CSRF_TOKEN = BrowserSessions.class.getName() + ".csrfToken";

    private BrowserSessions() {
    }

    public static SignInTransaction begin(HttpServletRequest request) {
        SignInTransaction transaction = Pkce.newTransaction();
        request.getSession(true).setAttribute(TRANSACTION, transaction);
        return transaction;
    }

    public static Optional<SignInTransaction> takeTransaction(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null || !(session.getAttribute(TRANSACTION) instanceof SignInTransaction transaction)) {
            return Optional.empty();
        }
        session.removeAttribute(TRANSACTION);
        return Optional.of(transaction);
    }

    /**
     * Signs the browser in on a new HTTP session, so neither a session identifier nor a CSRF token planted before the
     * sign-in is worth anything after it, and returns the new session's CSRF token.
     */
    public static String establish(HttpServletRequest request, AuthSession authSession) {
        end(request);
        HttpSession session = request.getSession(true);
        session.setAttribute(SESSION, authSession);
        String csrfToken = CsrfTokens.generate();
        session.setAttribute(CSRF_TOKEN, csrfToken);
        return csrfToken;
    }

    public static Optional<AuthSession> current(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null || !(session.getAttribute(SESSION) instanceof AuthSession authSession)) {
            return Optional.empty();
        }
        return Optional.of(authSession);
    }

    /**
     * The CSRF token of a signed-in browser, or nothing when it is not signed in. A session signed in before it held a
     * token is given one here, so it can go on making changes without signing in again.
     */
    public static Optional<String> csrfToken(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null || !(session.getAttribute(SESSION) instanceof AuthSession)) {
            return Optional.empty();
        }
        if (session.getAttribute(CSRF_TOKEN) instanceof String csrfToken) {
            return Optional.of(csrfToken);
        }
        String csrfToken = CsrfTokens.generate();
        session.setAttribute(CSRF_TOKEN, csrfToken);
        return Optional.of(csrfToken);
    }

    public static void replace(HttpServletRequest request, AuthSession authSession) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.setAttribute(SESSION, authSession);
        }
    }

    public static void end(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
    }
}
