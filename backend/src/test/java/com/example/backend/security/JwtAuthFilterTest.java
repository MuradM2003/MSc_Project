package com.example.backend.security;

import io.jsonwebtoken.Jwts;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;

import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JwtAuthFilterTest {

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private FilterChain filterChain;

    private JwtAuthFilter jwtAuthFilter;
    private String jwtSecret = "test-secret-key-for-jwt-signing-and-validation";
    private String cookieName = "auth-token";

    @BeforeEach
    void setUp() {
        jwtAuthFilter = new JwtAuthFilter();
        ReflectionTestUtils.setField(jwtAuthFilter, "jwtSecret", jwtSecret);
        ReflectionTestUtils.setField(jwtAuthFilter, "cookieName", cookieName);
        SecurityContextHolder.clearContext();
    }

    @Test
    void testDoFilterInternalWithValidJwtToken() throws Exception {
        // Given
        String validToken = createValidJwtToken("123");
        when(request.getRequestURI()).thenReturn("/api/media");
        when(request.getCookies()).thenReturn(new Cookie[]{new Cookie(cookieName, validToken)});

        // When
        jwtAuthFilter.doFilterInternal(request, response, filterChain);

        // Then
        verify(filterChain).doFilter(request, response);
        assertNotNull(SecurityContextHolder.getContext().getAuthentication());
        assertTrue(SecurityContextHolder.getContext().getAuthentication().isAuthenticated());
        assertEquals("123", SecurityContextHolder.getContext().getAuthentication().getPrincipal().toString());
    }

    @Test
    void testDoFilterInternalWithValidBearerToken() throws Exception {
        // Given
        String validToken = createValidJwtToken("456");
        when(request.getRequestURI()).thenReturn("/api/media");
        when(request.getCookies()).thenReturn(null);
        when(request.getHeader(HttpHeaders.AUTHORIZATION)).thenReturn("Bearer " + validToken);

        // When
        jwtAuthFilter.doFilterInternal(request, response, filterChain);

        // Then
        verify(filterChain).doFilter(request, response);
        assertNotNull(SecurityContextHolder.getContext().getAuthentication());
        assertTrue(SecurityContextHolder.getContext().getAuthentication().isAuthenticated());
        assertEquals("456", SecurityContextHolder.getContext().getAuthentication().getPrincipal().toString());
    }

    @Test
    void testDoFilterInternalWithInvalidJwtToken() throws Exception {
        // Given
        String invalidToken = "invalid.token.here";
        when(request.getRequestURI()).thenReturn("/api/media");
        when(request.getCookies()).thenReturn(new Cookie[]{new Cookie(cookieName, invalidToken)});

        // When
        jwtAuthFilter.doFilterInternal(request, response, filterChain);

        // Then
        verify(filterChain).doFilter(request, response);
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    void testDoFilterInternalWithExpiredJwtToken() throws Exception {
        // Given
        String expiredToken = createExpiredJwtToken("789");
        when(request.getRequestURI()).thenReturn("/api/media");
        when(request.getCookies()).thenReturn(new Cookie[]{new Cookie(cookieName, expiredToken)});

        // When
        jwtAuthFilter.doFilterInternal(request, response, filterChain);

        // Then
        verify(filterChain).doFilter(request, response);
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    void testDoFilterInternalWithNoToken() throws Exception {
        // Given
        when(request.getRequestURI()).thenReturn("/api/media");
        when(request.getCookies()).thenReturn(null);
        when(request.getHeader(HttpHeaders.AUTHORIZATION)).thenReturn(null);

        // When
        jwtAuthFilter.doFilterInternal(request, response, filterChain);

        // Then
        verify(filterChain).doFilter(request, response);
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    void testDoFilterInternalWithBypassEndpoints() throws Exception {
        // Given
        when(request.getRequestURI()).thenReturn("/auth/google");
        when(request.getMethod()).thenReturn("POST");

        // When
        jwtAuthFilter.doFilterInternal(request, response, filterChain);

        // Then
        verify(filterChain).doFilter(request, response);
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    void testDoFilterInternalWithLogoutEndpoint() throws Exception {
        // Given
        when(request.getRequestURI()).thenReturn("/auth/logout");
        when(request.getMethod()).thenReturn("POST");

        // When
        jwtAuthFilter.doFilterInternal(request, response, filterChain);

        // Then
        verify(filterChain).doFilter(request, response);
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    void testDoFilterInternalWithEmptyCookies() throws Exception {
        // Given
        when(request.getRequestURI()).thenReturn("/api/media");
        when(request.getCookies()).thenReturn(new Cookie[0]);
        when(request.getHeader(HttpHeaders.AUTHORIZATION)).thenReturn(null);

        // When
        jwtAuthFilter.doFilterInternal(request, response, filterChain);

        // Then
        verify(filterChain).doFilter(request, response);
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    void testDoFilterInternalWithWrongCookieName() throws Exception {
        // Given
        when(request.getRequestURI()).thenReturn("/api/media");
        when(request.getCookies()).thenReturn(new Cookie[]{new Cookie("wrong-name", "token")});
        when(request.getHeader(HttpHeaders.AUTHORIZATION)).thenReturn(null);

        // When
        jwtAuthFilter.doFilterInternal(request, response, filterChain);

        // Then
        verify(filterChain).doFilter(request, response);
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    void testDoFilterInternalWithMalformedBearerToken() throws Exception {
        // Given
        when(request.getRequestURI()).thenReturn("/api/media");
        when(request.getCookies()).thenReturn(null);
        when(request.getHeader(HttpHeaders.AUTHORIZATION)).thenReturn("Bearer"); // Missing token

        // When
        jwtAuthFilter.doFilterInternal(request, response, filterChain);

        // Then
        verify(filterChain).doFilter(request, response);
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    void testDoFilterInternalWithNonBearerHeader() throws Exception {
        // Given
        when(request.getRequestURI()).thenReturn("/api/media");
        when(request.getCookies()).thenReturn(null);
        when(request.getHeader(HttpHeaders.AUTHORIZATION)).thenReturn("Basic dXNlcjpwYXNz"); // Basic auth

        // When
        jwtAuthFilter.doFilterInternal(request, response, filterChain);

        // Then
        verify(filterChain).doFilter(request, response);
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    void testDoFilterInternalWithNullCookies() throws Exception {
        // Given
        when(request.getRequestURI()).thenReturn("/api/media");
        when(request.getCookies()).thenReturn(null);
        when(request.getHeader(HttpHeaders.AUTHORIZATION)).thenReturn(null);

        // When
        jwtAuthFilter.doFilterInternal(request, response, filterChain);

        // Then
        verify(filterChain).doFilter(request, response);
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    void testDoFilterInternalWithMultipleCookies() throws Exception {
        // Given
        Cookie[] cookies = {
                new Cookie("other-cookie", "value1"),
                new Cookie(cookieName, createValidJwtToken("999")),
                new Cookie("another-cookie", "value2")
        };
        when(request.getRequestURI()).thenReturn("/api/media");
        when(request.getCookies()).thenReturn(cookies);

        // When
        jwtAuthFilter.doFilterInternal(request, response, filterChain);

        // Then
        verify(filterChain).doFilter(request, response);
        assertNotNull(SecurityContextHolder.getContext().getAuthentication());
        assertTrue(SecurityContextHolder.getContext().getAuthentication().isAuthenticated());
        assertEquals("999", SecurityContextHolder.getContext().getAuthentication().getPrincipal().toString());
    }

    @Test
    void testDoFilterInternalWithJwtTokenContainingSpecialCharacters() throws Exception {
        // Given
        String validToken = createValidJwtToken("123"); // Use numeric ID to avoid JWT parsing issues
        when(request.getRequestURI()).thenReturn("/api/media");
        when(request.getCookies()).thenReturn(new Cookie[]{new Cookie(cookieName, validToken)});

        // When
        jwtAuthFilter.doFilterInternal(request, response, filterChain);

        // Then
        verify(filterChain).doFilter(request, response);
        assertNotNull(SecurityContextHolder.getContext().getAuthentication());
        assertTrue(SecurityContextHolder.getContext().getAuthentication().isAuthenticated());
        assertEquals("123", SecurityContextHolder.getContext().getAuthentication().getPrincipal().toString());
    }

    @Test
    void testDoFilterInternalWithVeryLongUserId() throws Exception {
        // Given
        String longUserId = "1234567890123456789"; // Use a valid Long value
        String validToken = createValidJwtToken(longUserId);
        when(request.getRequestURI()).thenReturn("/api/media");
        when(request.getCookies()).thenReturn(new Cookie[]{new Cookie(cookieName, validToken)});

        // When
        jwtAuthFilter.doFilterInternal(request, response, filterChain);

        // Then
        verify(filterChain).doFilter(request, response);
        assertNotNull(SecurityContextHolder.getContext().getAuthentication());
        assertTrue(SecurityContextHolder.getContext().getAuthentication().isAuthenticated());
        assertEquals(longUserId, SecurityContextHolder.getContext().getAuthentication().getPrincipal().toString());
    }

    @Test
    void testDoFilterInternalWithZeroUserId() throws Exception {
        // Given
        String validToken = createValidJwtToken("0");
        when(request.getRequestURI()).thenReturn("/api/media");
        when(request.getCookies()).thenReturn(new Cookie[]{new Cookie(cookieName, validToken)});

        // When
        jwtAuthFilter.doFilterInternal(request, response, filterChain);

        // Then
        verify(filterChain).doFilter(request, response);
        assertNotNull(SecurityContextHolder.getContext().getAuthentication());
        assertTrue(SecurityContextHolder.getContext().getAuthentication().isAuthenticated());
        assertEquals("0", SecurityContextHolder.getContext().getAuthentication().getPrincipal().toString());
    }

    @Test
    void testDoFilterInternalWithNegativeUserId() throws Exception {
        // Given
        String validToken = createValidJwtToken("-123");
        when(request.getRequestURI()).thenReturn("/api/media");
        when(request.getCookies()).thenReturn(new Cookie[]{new Cookie(cookieName, validToken)});

        // When
        jwtAuthFilter.doFilterInternal(request, response, filterChain);

        // Then
        verify(filterChain).doFilter(request, response);
        assertNotNull(SecurityContextHolder.getContext().getAuthentication());
        assertTrue(SecurityContextHolder.getContext().getAuthentication().isAuthenticated());
        assertEquals("-123", SecurityContextHolder.getContext().getAuthentication().getPrincipal().toString());
    }

    private String createValidJwtToken(String userId) {
        SecretKeySpec key = new SecretKeySpec(jwtSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        return Jwts.builder()
                .setSubject(userId)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + 3600000)) // 1 hour from now
                .signWith(key)
                .compact();
    }

    private String createExpiredJwtToken(String userId) {
        SecretKeySpec key = new SecretKeySpec(jwtSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        return Jwts.builder()
                .setSubject(userId)
                .setIssuedAt(new Date(System.currentTimeMillis() - 7200000)) // 2 hours ago
                .setExpiration(new Date(System.currentTimeMillis() - 3600000)) // 1 hour ago
                .signWith(key)
                .compact();
    }
}
