package com.vertyll.jakartaeeapi.common.exception;

import java.io.Serializable;

/**
 * Why a request was refused. Each module lists its own reasons in an enum that implements this; the status each is
 * answered with is the web adapter's concern.
 */
public interface ErrorCode extends Serializable {

    /** The message key a client renders, the {@code code} of the problem document. */
    String key();
}
