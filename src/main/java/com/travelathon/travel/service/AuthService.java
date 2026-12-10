package com.travelathon.travel.service;

import com.travelathon.travel.entity.User;
import com.travelathon.travel.exception.ApiException;
import com.travelathon.travel.exception.ErrorCode;
import com.travelathon.travel.repository.UserRepository;
import com.travelathon.travel.util.JwtUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.regex.Pattern;

/**
 * Authentication service. Registration and login both validate input on the
 * backend independently of any frontend validation.
 *
 * <p>Login intentionally returns the same error for a nonexistent email and a
 * wrong password, so it never reveals whether an email exists. Passwords and
 * password hashes are never logged or returned.
 */
@Service
public class AuthService {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private static final Pattern PASSWORD_STRENGTH_PATTERN =
            Pattern.compile("(?=.*[A-Z])(?=.*[a-z])(?=.*\\d)(?=.*[^A-Za-z\\d])");

    private static final int PASSWORD_MIN_LENGTH = 8;
    private static final int PASSWORD_MAX_LENGTH = 64;

    private final UserRepository repo;
    private final PasswordEncoder encoder;
    private final JwtUtil jwtUtil;

    public AuthService(UserRepository repo,
                       PasswordEncoder encoder,
                       JwtUtil jwtUtil) {
        this.repo = repo;
        this.encoder = encoder;
        this.jwtUtil = jwtUtil;
    }

    public void signup(String name, String email, String password) {

        if (isBlank(name) || isBlank(email) || isBlank(password)) {
            throw new ApiException(ErrorCode.REQUIRED_FIELDS_MISSING);
        }

        if (!isValidEmail(email)) {
            throw new ApiException(ErrorCode.INVALID_EMAIL);
        }

        if (password.length() < PASSWORD_MIN_LENGTH) {
            throw new ApiException(ErrorCode.PASSWORD_TOO_SHORT);
        }

        if (password.length() > PASSWORD_MAX_LENGTH) {
            throw new ApiException(ErrorCode.PASSWORD_TOO_LONG);
        }

        if (!isStrongPassword(password)) {
            throw new ApiException(ErrorCode.WEAK_PASSWORD);
        }

        if (repo.findByEmail(email).isPresent()) {
            throw new ApiException(ErrorCode.EMAIL_ALREADY_EXISTS);
        }

        User u = new User();
        u.setName(name);
        u.setEmail(email);
        u.setPassword(encoder.encode(password));

        repo.save(u);
    }

    public String login(String email, String password) {

        if (isBlank(email) || isBlank(password)) {
            throw new ApiException(ErrorCode.REQUIRED_FIELDS_MISSING);
        }

        // Look up the user but never distinguish "not found" from "wrong
        // password" in the response - both yield INVALID_CREDENTIALS.
        User user = repo.findByEmail(email).orElse(null);

        boolean passwordMatches = user != null && encoder.matches(password, user.getPassword());
        if (!passwordMatches) {
            // Do not log the email or the password here.
            throw new ApiException(ErrorCode.INVALID_CREDENTIALS);
        }

        return jwtUtil.generateToken(email);
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private static boolean isValidEmail(String email) {
        return EMAIL_PATTERN.matcher(email).matches();
    }

    private static boolean isStrongPassword(String password) {
        return PASSWORD_STRENGTH_PATTERN.matcher(password).find();
    }
}
