package com.travelathon.travel.util;

import com.travelathon.travel.dto.ApiResponse;
import com.travelathon.travel.exception.ErrorCode;
import com.travelathon.travel.repository.RevokedTokenRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.SignatureException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

/**
 * Extracts the JWT from the {@code Authorization: Bearer <token>} header,
 * validates it, checks the token blacklist, and sets the authenticated email
 * into Spring Security's {@code SecurityContext} so controllers can resolve
 * the current user via {@code @AuthenticationPrincipal}.
 *
 * <p>Unlike before, a token that is present but malformed, expired, revoked or
 * otherwise invalid now produces a standardized 401 JSON error response with a
 * specific error code ({@code MALFORMED_TOKEN}, {@code TOKEN_EXPIRED},
 * {@code TOKEN_REVOKED} or {@code INVALID_TOKEN}) instead of being silently
 * ignored. A missing token on a protected endpoint is handled by
 * {@link com.travelathon.travel.config.JwtAuthenticationEntryPoint} with
 * code {@code TOKEN_MISSING}. Revoked tokens can never be reused.
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final RevokedTokenRepository revokedTokenRepository;
    private final ObjectMapper objectMapper;

    public JwtAuthenticationFilter(JwtUtil jwtUtil,
                                   RevokedTokenRepository revokedTokenRepository,
                                   ObjectMapper objectMapper) {
        this.jwtUtil = jwtUtil;
        this.revokedTokenRepository = revokedTokenRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        final String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            // No token at all: let the request through unauthenticated. Protected
            // endpoints are rejected later by JwtAuthenticationEntryPoint (TOKEN_MISSING).
            filterChain.doFilter(request, response);
            return;
        }

        final String token = authHeader.substring(7);
        if (token.isBlank()) {
            writeUnauthorized(response, ErrorCode.MALFORMED_TOKEN);
            return;
        }

        final String email;
        final String jti;
        try {
            email = jwtUtil.extractEmail(token);
            jti = jwtUtil.extractId(token);
        } catch (ExpiredJwtException ex) {
            writeUnauthorized(response, ErrorCode.TOKEN_EXPIRED);
            return;
        } catch (MalformedJwtException | IllegalArgumentException ex) {
            writeUnauthorized(response, ErrorCode.MALFORMED_TOKEN);
            return;
        } catch (SignatureException ex) {
            writeUnauthorized(response, ErrorCode.INVALID_TOKEN);
            return;
        } catch (JwtException ex) {
            writeUnauthorized(response, ErrorCode.INVALID_TOKEN);
            return;
        }

        // Reject blacklisted tokens immediately - they can never be reused.
        if (email != null && revokedTokenRepository.existsByJti(jti)) {
            writeUnauthorized(response, ErrorCode.TOKEN_REVOKED);
            return;
        }

        if (email != null
                && SecurityContextHolder.getContext().getAuthentication() == null) {

            UsernamePasswordAuthenticationToken authToken =
                    new UsernamePasswordAuthenticationToken(
                            email,
                            null,
                            Collections.emptyList()
                    );
            authToken.setDetails(
                    new WebAuthenticationDetailsSource().buildDetails(request)
            );
            SecurityContextHolder.getContext().setAuthentication(authToken);
        }

        filterChain.doFilter(request, response);
    }

    private void writeUnauthorized(HttpServletResponse response, ErrorCode code) throws IOException {
        response.setStatus(code.getHttpStatus());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        objectMapper.writeValue(response.getWriter(),
                ApiResponse.error(code.getHttpStatus(), code.name(), code.getDefaultMessage()));
    }
}
