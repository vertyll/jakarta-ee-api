package com.vertyll.jakartaeeapi.auth.domain;

import java.io.Serial;

import com.vertyll.jakartaeeapi.common.exception.BaseBusinessException;
import com.vertyll.jakartaeeapi.common.exception.ErrorCode;

/**
 * Why a sign-in, a refresh or a token was refused, by the message key a client renders: the person's credentials or
 * session were refused, or Keycloak could not be reached. How each is answered over HTTP is the web adapter's concern.
 */
public final class AuthException extends BaseBusinessException {

    @Serial
    private static final long serialVersionUID = 1L;

    private AuthException(ErrorCode error, Throwable cause) {
        super(error, cause);
    }

    private AuthException(ErrorCode error) {
        super(error);
    }

    public static AuthException rejected(AuthError error, Throwable cause) {
        return new AuthException(error, cause);
    }

    public static AuthException rejected(AuthError error) {
        return new AuthException(error);
    }

    public static AuthException unavailable(Throwable cause) {
        return new AuthException(AuthError.IDENTITY_PROVIDER_UNAVAILABLE, cause);
    }

    public static AuthException unavailable() {
        return new AuthException(AuthError.IDENTITY_PROVIDER_UNAVAILABLE);
    }

    /** The same refusal, raised again for a caller who waited on another's refresh. */
    public static AuthException copyOf(AuthException failure) {
        return new AuthException(failure.getErrorCode(), failure);
    }

    /** Whether Keycloak could not be reached, rather than having refused the person. */
    public boolean isUnavailable() {
        return getErrorCode() == AuthError.IDENTITY_PROVIDER_UNAVAILABLE;
    }
}
