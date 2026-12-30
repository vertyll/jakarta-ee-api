package com.vertyll.jakartaeeapi.common.problem;

import com.vertyll.jakartaeeapi.common.exception.ErrorCode;

/** The refusals that belong to no one module. */
public enum CommonError implements ErrorCode {

    AUTHENTICATION_REQUIRED("errors.auth.authenticationRequired"),
    ACCESS_DENIED("errors.auth.accessDenied"),
    UNEXPECTED("errors.unexpected"),
    VALIDATION_FAILED("errors.validation.failed");

    private final String key;

    CommonError(String key) {
        this.key = key;
    }

    @Override
    public String key() {
        return key;
    }

    /** Whether it says no more than its status; each of the others is described in {@code docs/problems.md}. */
    public boolean isOfStatus() {
        return this != VALIDATION_FAILED;
    }
}
