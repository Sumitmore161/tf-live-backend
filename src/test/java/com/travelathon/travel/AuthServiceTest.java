package com.travelathon.travel;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.travelathon.travel.entity.User;
import com.travelathon.travel.exception.ApiException;
import com.travelathon.travel.exception.ErrorCode;
import com.travelathon.travel.repository.UserRepository;
import com.travelathon.travel.service.AuthService;
import com.travelathon.travel.util.JwtUtil;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Unit tests for {@link AuthService} registration and login validation.
 * No database is required: {@link UserRepository}, {@link PasswordEncoder} and
 * {@link JwtUtil} are mocked.
 */
class AuthServiceTest {

    private UserRepository userRepository;
    private PasswordEncoder passwordEncoder;
    private JwtUtil jwtUtil;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        passwordEncoder = mock(PasswordEncoder.class);
        jwtUtil = mock(JwtUtil.class);
        authService = new AuthService(userRepository, passwordEncoder, jwtUtil);
    }

    @Test
    void signupSucceedsForValidInput() {
        when(userRepository.findByEmail("sumit@example.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("Str0ng!Pass")).thenReturn("hashed");

        authService.signup("Sumit", "sumit@example.com", "Str0ng!Pass");
    }

    @Test
    void signupRejectsDuplicateEmail() {
        User existing = new User();
        existing.setEmail("sumit@example.com");
        existing.setPassword("hashed");
        when(userRepository.findByEmail("sumit@example.com")).thenReturn(Optional.of(existing));

        ApiException ex = assertThrowsApi(() ->
                authService.signup("Sumit", "sumit@example.com", "Str0ng!Pass"));

        assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.EMAIL_ALREADY_EXISTS);
        assertThat(ex.getHttpStatus()).isEqualTo(409);
    }

    @Test
    void signupRejectsMissingFields() {
        ApiException ex = assertThrowsApi(() -> authService.signup(null, "", "  "));

        assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.REQUIRED_FIELDS_MISSING);
        assertThat(ex.getHttpStatus()).isEqualTo(400);
    }

    @Test
    void signupRejectsInvalidEmail() {
        ApiException ex = assertThrowsApi(() ->
                authService.signup("Sumit", "not-an-email", "Str0ng!Pass"));

        assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.INVALID_EMAIL);
        assertThat(ex.getHttpStatus()).isEqualTo(400);
    }

    @Test
    void signupRejectsShortPassword() {
        ApiException ex = assertThrowsApi(() ->
                authService.signup("Sumit", "sumit@example.com", "Abc1!"));

        assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.PASSWORD_TOO_SHORT);
        assertThat(ex.getHttpStatus()).isEqualTo(400);
    }

    @Test
    void signupRejectsLongPassword() {
        String tooLong = "Xx1!Aa2#".repeat(9); // 72 chars, over the 64 limit
        ApiException ex = assertThrowsApi(() ->
                authService.signup("Sumit", "sumit@example.com", tooLong));

        assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.PASSWORD_TOO_LONG);
        assertThat(ex.getHttpStatus()).isEqualTo(400);
    }

    @Test
    void signupRejectsWeakPassword() {
        ApiException ex = assertThrowsApi(() ->
                authService.signup("Sumit", "sumit@example.com", "password"));

        assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.WEAK_PASSWORD);
        assertThat(ex.getHttpStatus()).isEqualTo(400);
    }

    @Test
    void loginSucceedsForValidCredentials() {
        User user = new User();
        user.setEmail("sumit@example.com");
        user.setPassword("hashed");
        when(userRepository.findByEmail("sumit@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("Str0ng!Pass", "hashed")).thenReturn(true);
        when(jwtUtil.generateToken("sumit@example.com")).thenReturn("token-123");

        String token = authService.login("sumit@example.com", "Str0ng!Pass");

        assertThat(token).isEqualTo("token-123");
    }

    @Test
    void loginRejectsWrongPasswordWithSameErrorAsMissingUser() {
        User user = new User();
        user.setEmail("sumit@example.com");
        user.setPassword("hashed");
        when(userRepository.findByEmail("sumit@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong", "hashed")).thenReturn(false);

        ApiException ex = assertThrowsApi(() ->
                authService.login("sumit@example.com", "wrong"));

        assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.INVALID_CREDENTIALS);
        assertThat(ex.getHttpStatus()).isEqualTo(401);
    }

    @Test
    void loginRejectsNonexistentUserWithSameErrorAsWrongPassword() {
        when(userRepository.findByEmail("unknown@example.com")).thenReturn(Optional.empty());
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(true);

        ApiException ex = assertThrowsApi(() ->
                authService.login("unknown@example.com", "Str0ng!Pass"));

        assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.INVALID_CREDENTIALS);
        assertThat(ex.getHttpStatus()).isEqualTo(401);
    }

    @Test
    void loginRejectsMissingFields() {
        ApiException missingEmail = assertThrowsApi(() ->
                authService.login("", "Str0ng!Pass"));
        assertThat(missingEmail.getErrorCode()).isEqualTo(ErrorCode.REQUIRED_FIELDS_MISSING);

        ApiException missingPassword = assertThrowsApi(() ->
                authService.login("sumit@example.com", ""));
        assertThat(missingPassword.getErrorCode()).isEqualTo(ErrorCode.REQUIRED_FIELDS_MISSING);
    }

    /**
     * Runs {@code action} and returns the {@link ApiException} it throws,
     * failing the test if no ApiException is thrown.
     */
    private static ApiException assertThrowsApi(ThrowableAction action) {
        try {
            action.run();
            throw new AssertionError("Expected ApiException to be thrown");
        } catch (ApiException ex) {
            return ex;
        } catch (Throwable ex) {
            throw new AssertionError("Expected ApiException but got " + ex.getClass().getName(), ex);
        }
    }

    @FunctionalInterface
    private interface ThrowableAction {
        void run() throws Throwable;
    }
}
