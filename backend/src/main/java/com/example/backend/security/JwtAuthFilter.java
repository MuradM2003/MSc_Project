package com.example.backend.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    @Value("${app.jwt.secret}")
    private String jwtSecret;

    @Value("${app.jwt.cookie-name}")
    private String cookieName;

    private SecretKeySpec key() {
        return new SecretKeySpec(jwtSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {

        // Skip JWT processing for permitAll endpoints
        String requestURI = req.getRequestURI();
        if (requestURI.equals("/auth/google") || requestURI.equals("/auth/logout") || 
            (requestURI.equals("/api/watchlist") && "PUT".equals(req.getMethod()))) {
            System.out.println("⚡ BYPASSING JWT for: " + req.getMethod() + " " + requestURI);
            chain.doFilter(req, res);
            return;
        }

        String token = readToken(req);
        System.out.println("Request to: " + requestURI + ", Token present: " + (token != null));
        if (token != null) {
            try {
                Claims claims = Jwts.parserBuilder()
                        .setSigningKey(key())
                        .build()
                        .parseClaimsJws(token)
                        .getBody();

                Long userId = Long.valueOf(claims.getSubject());
                var auth = new AbstractAuthenticationToken(AuthorityUtils.NO_AUTHORITIES) {
                    @Override public Object getCredentials() { return token; }
                    @Override public Object getPrincipal() { return userId; }
                };
                auth.setAuthenticated(true);
                SecurityContextHolder.getContext().setAuthentication(auth);
                System.out.println("✅ Authentication successful for user: " + userId + " on " + requestURI);
            } catch (Exception e) {
                System.err.println("❌ JWT token validation failed for " + requestURI + ": " + e.getMessage());
                // invalid token -> unauthenticated
            }
        } else {
            System.err.println("❌ No JWT token found in request to: " + requestURI);
        }
        chain.doFilter(req, res);
    }

    private String readToken(HttpServletRequest req) {
        // 1) Cookie
        if (req.getCookies() != null) {
            System.out.println("Cookies present: " + req.getCookies().length);
            for (Cookie c : req.getCookies()) {
                System.out.println("Cookie: " + c.getName() + " (looking for: " + cookieName + ")");
                if (cookieName.equals(c.getName())) {
                    System.out.println("Found auth cookie!");
                    return c.getValue();
                }
            }
        } else {
            System.out.println("No cookies in request");
        }
        // 2) Authorization: Bearer
        String h = req.getHeader(HttpHeaders.AUTHORIZATION);
        if (h != null && h.startsWith("Bearer ")) {
            System.out.println("Found Authorization header");
            return h.substring(7);
        }
        return null;
    }
}
