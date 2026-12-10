package com.travelathon.travel.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.Instant;

/**
 * Standardized API response envelope used by all controllers.
 *
 * <p>Success payload:
 * <pre>
 * {
 *   "success": true,
 *   "statusCode": 200,
 *   "message": "Operation completed successfully",
 *   "data": {}
 * }
 * </pre>
 *
 * <p>Error payload:
 * <pre>
 * {
 *   "success": false,
 *   "statusCode": 400,
 *   "errorCode": "VALIDATION_ERROR",
 *   "message": "Invalid request data",
 *   "timestamp": "2026-12-10T08:30:00Z"
 * }
 * </pre>
 *
 * <p>Null fields are omitted from the JSON so success responses carry no
 * {@code errorCode} and error responses carry no {@code data}.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {

    private boolean success;
    private Integer statusCode;
    private String errorCode;
    private String message;
    private T data;
    private String timestamp;

    public ApiResponse() {
        this.timestamp = Instant.now().toString();
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public Integer getStatusCode() {
        return statusCode;
    }

    public void setStatusCode(Integer statusCode) {
        this.statusCode = statusCode;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    /**
     * Builds a success response.
     */
    public static <T> ApiResponse<T> success(String message, T data) {
        ApiResponse<T> response = new ApiResponse<>();
        response.success = true;
        response.message = message;
        response.data = data;
        return response;
    }

    /**
     * Builds an error response.
     */
    public static <T> ApiResponse<T> error(Integer statusCode, String errorCode, String message) {
        ApiResponse<T> response = new ApiResponse<>();
        response.success = false;
        response.statusCode = statusCode;
        response.errorCode = errorCode;
        response.message = message;
        return response;
    }
}
