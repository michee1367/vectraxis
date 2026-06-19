package com.vectraxis.common.config;

import java.io.IOException;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

//@Component
//@Profile("dev")
//@Order(-100)
public class DevMockAuthFilter extends OncePerRequestFilter {

    private static final UUID DEV_USER_ID = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        if (SecurityContextHolder.getContext().getAuthentication() == null
                && !request.getRequestURI().startsWith("/actuator")) {
            Jwt jwt = Jwt.withTokenValue("dev-token")
                    .header("alg", "none")
                    .subject(DEV_USER_ID.toString())
                    .claim("realm_access", Map.of("roles", List.of("CUSTOMER", "SERVICE")))
                    .claim("mfa_verified", true)
                    .issuedAt(Instant.now())
                    .expiresAt(Instant.now().plusSeconds(3600))
                    .build();
            
            var authorities = List.of(
                new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_CUSTOMER"),
                new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_SERVICE")
            );
            // 2. Utilisez le constructeur à deux arguments (jwt, authorities)
            var authToken = new JwtAuthenticationToken(jwt, authorities);
            
            SecurityContextHolder.getContext().setAuthentication(authToken);
        }
        filterChain.doFilter(request, response);
    }
}
