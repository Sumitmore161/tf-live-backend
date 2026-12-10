package com.travelathon.travel.controller;

import com.travelathon.travel.dto.ApiResponse;
import com.travelathon.travel.dto.AuthResponse;
import com.travelathon.travel.dto.SignupRequest;
import com.travelathon.travel.dto.AuthRequest;
import com.travelathon.travel.entity.RevokedToken;
import com.travelathon.travel.repository.RevokedTokenRepository;
import com.travelathon.travel.service.AuthService;
import com.travelathon.travel.util.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin
public class AuthController {

    private final AuthService service;
    private final RevokedTokenRepository revokedTokenRepository;
    private final JwtUtil jwtUtil;

    public AuthController(AuthService service,
                          RevokedTokenRepository revokedTokenRepository,
                          JwtUtil jwtUtil) {
        this.service = service;
        this.revokedTokenRepository = revokedTokenRepository;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/signup")
    public ResponseEntity<ApiResponse<Void>> signup(@RequestBody SignupRequest req) {

        service.signup(req.name, req.email, req.password);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Registration successful", null));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@RequestBody AuthRequest req) {

        String token = service.login(req.email, req.password);
        return ResponseEntity.ok()
                .body(ApiResponse.success("Login successful", new AuthResponse(token)));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(HttpServletRequest request,
                                                    @AuthenticationPrincipal String email) {

        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            String jti = jwtUtil.extractId(token);
            Date expiration = jwtUtil.extractExpiration(token);

            RevokedToken revokedToken =
                    new RevokedToken();
            revokedToken.setJti(jti);
            revokedToken.setEmail(email);
            revokedToken.setRevokedAt(LocalDateTime.now());
            revokedToken.setExpiresAt(
                    expiration.toInstant()
                            .atZone(ZoneId.systemDefault())
                            .toLocalDateTime()
            );

            revokedTokenRepository.save(revokedToken);
        }

        return ResponseEntity.ok()
                .body(ApiResponse.success("Logout successful", null));
    }
}
