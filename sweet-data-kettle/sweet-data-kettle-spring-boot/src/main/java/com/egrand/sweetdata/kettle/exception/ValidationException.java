package com.egrand.sweetdata.kettle.exception;

import com.egrand.sweetdata.core.interceptor.ErrorCode;
import org.springframework.http.HttpStatus;

/**
 * 参数以及数据格式校验异常.
 */
public class ValidationException extends DpException {

    public ValidationException(final int statusCode, final String message) {
        super(statusCode, message);
    }

    public ValidationException(final ErrorCode errorCode, final String message) {
        super(errorCode.getCode(), message);
    }

    public ValidationException(final int statusCode, final String message, final HttpStatus httpStatus) {
        super(statusCode, message, httpStatus);
    }

    public ValidationException(final int statusCode, final String message, final Throwable cause) {
        super(statusCode, message, cause);
    }
}
