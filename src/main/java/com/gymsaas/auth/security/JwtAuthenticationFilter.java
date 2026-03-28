package com.gymsaas.auth.security;

import com.gymsaas.common.tenant.TenantContext;
import com.gymsaas.user.entity.User;
import com.gymsaas.user.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

/**
 * JWT authentication filter — runs once per request.
 * Extracts JWT from Authorization header, validates it,
 * sets SecurityContext, and populates TenantContext with gym_id.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenProvider jwtTokenProvider;
    private final UserRepository userRepository;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String requestId = UUID.randomUUID().toString().substring(0, 8);

        try {
            String token = extractToken(request);

            if (StringUtils.hasText(token) && jwtTokenProvider.validateToken(token)
                    && jwtTokenProvider.isAccessToken(token)) {

                String userId = jwtTokenProvider.getUserId(token);
                String gymId = jwtTokenProvider.getGymId(token);
                String role = jwtTokenProvider.getRole(token);

                // Set TenantContext
                TenantContext.setCurrentGymId(gymId);
                TenantContext.setCurrentUserId(userId);
                TenantContext.setCurrentUserRole(role);

                // Set MDC for structured logging
                MDC.put("requestId", requestId);
                MDC.put("gymId", gymId != null ? gymId : "");
                MDC.put("userId", userId != null ? userId : "");

                // Build Spring Security authentication
                var authorities = List.of(new SimpleGrantedAuthority("ROLE_" + role));
                var authToken = new UsernamePasswordAuthenticationToken(userId, null, authorities);
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                SecurityContextHolder.getContext().setAuthentication(authToken);

                log.debug("Authenticated request: userId={}, gymId={}, role={}", userId, gymId, role);
            }

            filterChain.doFilter(request, response);

        } finally {
            // CRITICAL: Clean up thread-local state to prevent leaks in thread pool
            TenantContext.clear();
            MDC.clear();
        }
    }

    private String extractToken(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getServletPath();
        return path.startsWith("/api/v1/auth/")
                || path.startsWith("/swagger-ui")
                || path.startsWith("/api-docs")
                || path.startsWith("/actuator/health");
    }
}
