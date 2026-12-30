package com.vertyll.jakartaeeapi.auth.infrastructure.web;

import com.vertyll.jakartaeeapi.common.exception.ErrorCode;

/** The refusals of a request before it reaches a use case. */
public enum AuthRequestError implements ErrorCode {

    CSRF_TOKEN_INVALID("errors.auth.csrfTokenInvalid");

    private final String key;

    AuthRequestError(String key) {
        this.key = key;
    }

    @Override
    public String key() {
        return key;
    }
}
