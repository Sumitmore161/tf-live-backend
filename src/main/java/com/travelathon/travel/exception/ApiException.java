package com.travelathon.travel.exception;

/**
 * Base exception for all application errors that must be rendered to the client
 * as a standardized error response. Carries an {@link ErrorCode} whose HTTP
 * status is used for the response.
 *
 * <p>Never expose stack traces, database errors or internal implementation
 * details through this exception - those are logged server-side by the global
 * exception handler and a generic message is sent to the client.
 */
public class ApiException extends RuntimeException {

    private final ErrorCode errorCode;

    public ApiException(ErrorCode errorCode) {
        super(errorCode.getDefaultMessage());
        this.errorCode = errorCode;
    }

    public ApiException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }

    public int getHttpStatus() {
        return errorCode.getHttpStatus();
    }
}
