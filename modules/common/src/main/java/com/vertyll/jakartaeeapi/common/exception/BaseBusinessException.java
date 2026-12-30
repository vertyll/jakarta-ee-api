package com.vertyll.jakartaeeapi.common.exception;

import java.io.Serial;

import lombok.Getter;

@Getter
public abstract class BaseBusinessException extends RuntimeException {
    @Serial
    private static final long serialVersionUID = 1L;

    private static final Object[] NO_ARGS = {};

    private final ErrorCode errorCode;

    private final transient Object[] args;

    protected BaseBusinessException(ErrorCode errorCode) {
        super(errorCode.key());
        this.errorCode = errorCode;
        this.args = NO_ARGS;
    }

    protected BaseBusinessException(ErrorCode errorCode, Object... args) {
        super(errorCode.key());
        this.errorCode = errorCode;
        this.args = args.clone();
    }

    protected BaseBusinessException(ErrorCode errorCode, Throwable cause) {
        super(errorCode.key(), cause);
        this.errorCode = errorCode;
        this.args = NO_ARGS;
    }

    protected BaseBusinessException(ErrorCode errorCode, Throwable cause, Object... args) {
        super(errorCode.key(), cause);
        this.errorCode = errorCode;
        this.args = args.clone();
    }

    public Object[] getArgs() {
        return args.clone();
    }
}
