package com.travelathon.travel.exception;

import org.springframework.http.HttpStatus;

/**
 * Application-wide error codes. Every client-facing error carries exactly one of
 * these codes so the frontend can render a predictable, frontend-friendly message
 * without parsing error text. The HTTP status is derived from the code, keeping
 * status and code consistent in one place.
 */
public enum ErrorCode {

    // --- Registration ---
    REGISTRATION_SUCCESS(201, "Registration successful"),
    EMAIL_ALREADY_EXISTS(409, "Email already exists"),
    INVALID_EMAIL(400, "Invalid email address"),
    PASSWORD_TOO_SHORT(400, "Password must be at least 8 characters"),
    PASSWORD_TOO_LONG(400, "Password must not exceed 64 characters"),
    WEAK_PASSWORD(400, "Password must contain at least one uppercase letter, one lowercase letter, one number and one special character"),
    REQUIRED_FIELDS_MISSING(400, "Missing required fields"),
    INVALID_REQUEST_BODY(400, "Invalid request body"),

    // --- Login ---
    LOGIN_SUCCESS(200, "Login successful"),
    INVALID_CREDENTIALS(401, "Invalid email or password"),
    ACCOUNT_DISABLED(403, "Account is disabled"),
    ACCOUNT_LOCKED(423, "Account is locked"),
    TOO_MANY_LOGIN_ATTEMPTS(429, "Too many login attempts. Please try again later"),

    // --- JWT / Authorization ---
    TOKEN_MISSING(401, "Authentication token is missing"),
    INVALID_TOKEN(401, "Invalid token"),
    TOKEN_EXPIRED(401, "Token has expired"),
    TOKEN_REVOKED(401, "Token has been revoked"),
    MALFORMED_TOKEN(401, "Malformed token"),
    FORBIDDEN(403, "Insufficient permissions"),
    REFRESH_TOKEN_EXPIRED(401, "Refresh token has expired"),
    REFRESH_TOKEN_REVOKED(401, "Refresh token has been revoked"),
    INVALID_REFRESH_TOKEN(401, "Invalid refresh token"),

    // --- User profile ---
    PROFILE_FETCHED(200, "Profile retrieved"),
    USER_NOT_FOUND(404, "User not found"),
    PROFILE_UPDATED(200, "Profile updated"),
    INVALID_PROFILE_DATA(400, "Invalid profile data"),
    AUTHENTICATION_REQUIRED(401, "Authentication required"),

    // --- General API errors ---
    RESOURCE_NOT_FOUND(404, "Resource not found"),
    METHOD_NOT_ALLOWED(405, "Method not allowed"),
    UNSUPPORTED_MEDIA_TYPE(415, "Unsupported media type"),
    PAYLOAD_TOO_LARGE(413, "Request payload too large"),
    VALIDATION_ERROR(400, "Validation error"),
    DATABASE_UNAVAILABLE(503, "Database unavailable"),
    INTERNAL_SERVER_ERROR(500, "Internal server error"),
    TOO_MANY_REQUESTS(429, "Too many requests");

    private final int httpStatus;
    private final String defaultMessage;

    ErrorCode(int httpStatus, String defaultMessage) {
        this.httpStatus = httpStatus;
        this.defaultMessage = defaultMessage;
    }

    public int getHttpStatus() {
        return httpStatus;
    }

    public String getDefaultMessage() {
        return defaultMessage;
    }

    public HttpStatus getHttpStatusEnum() {
        return HttpStatus.valueOf(httpStatus);
    }
}
