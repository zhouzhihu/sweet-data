package com.egrand.sweetdata.kettle.exception;

import com.egrand.sweetdata.core.interceptor.ErrorCode;
import org.springframework.http.HttpStatus;

/**
 * 系统异常.
 */
public class DpException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * 状态代码.
     */
    private int statusCode;

    /**
     * 提示信息.
     */
    private String message;

    /**
     * 响应状态码.
     */
    private HttpStatus httpStatus = HttpStatus.OK;

    public DpException(final ErrorCode errorCode, final String message) {
        this.statusCode = errorCode.getCode();
        this.message = message;
    }

    public DpException(final int statusCode, final String message) {
        this.statusCode = statusCode;
        this.message = message;
    }

    public DpException(final int statusCode, final String message, final HttpStatus httpStatus) {
        this.statusCode = statusCode;
        this.message = message;
        this.httpStatus = httpStatus;
    }

    public DpException(final int statusCode, final String message, final Throwable cause) {
        super(message, cause);
        this.statusCode = statusCode;
        this.message = message;
    }

    public DpException(final ErrorCode errorCode, final String message, final Throwable cause) {
        super(message, cause);
        this.statusCode = errorCode.getCode();
        this.message = message;
    }

    /**
     * get statusCode.
     *
     * @return statusCode
     */
    public int getStatusCode() {
        return statusCode;
    }

    /**
     * set statusCode.
     *
     * @param statusCode statusCode
     */
    public void setStatusCode(final int statusCode) {
        this.statusCode = statusCode;
    }

    @Override
    public String getMessage() {
        return message;
    }

    /**
     * set message.
     *
     * @param message string message
     */
    public void setMessage(final String message) {
        this.message = message;
    }

    /**
     * get httpStatus.
     *
     * @return httpStatus
     */
    public HttpStatus getHttpStatus() {
        return httpStatus;
    }

    /**
     * set httpStatus.
     *
     * @param httpStatus httpStatus
     */
    public void setHttpStatus(final HttpStatus httpStatus) {
        this.httpStatus = httpStatus;
    }
}
