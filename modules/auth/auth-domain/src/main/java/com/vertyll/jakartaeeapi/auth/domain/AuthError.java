package com.vertyll.jakartaeeapi.auth.domain;

import com.vertyll.jakartaeeapi.common.exception.ErrorCode;

/** Why a sign-in, a refresh or a token was refused, or could not be checked. */
public enum AuthError implements ErrorCode {

    SIGN_IN_REJECTED("errors.auth.signInRejected"),
    SESSION_EXPIRED("errors.auth.sessionExpired"),
    TOKEN_INVALID("errors.auth.tokenInvalid"),
    IDENTITY_PROVIDER_UNAVAILABLE("errors.auth.identityProviderUnavailable");

    private final String key;

    AuthError(String key) {
        this.key = key;
    }

    @Override
    public String key() {
        return key;
    }
}
