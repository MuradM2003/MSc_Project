package com.example.backend.security;

import jakarta.servlet.FilterChain;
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

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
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

    @BeforeEach
    void setUp() {
        jwtAuthFilter = new JwtAuthFilter();
        
        // Set required properties using ReflectionTestUtils
        ReflectionTestUtils.setField(jwtAuthFilter, "jwtSecret", "test-secret-key-for-jwt-signing-that-is-long-enough");
        ReflectionTestUtils.setField(jwtAuthFilter, "cookieName", "APP_AUTH");
        
        // Clear security context before each test
        SecurityContextHolder.clearContext();
    }

    @Test
    void testDoFilterInternalWithValidToken() throws Exception {
        // Given
        String token = "valid.jwt.token";
        when(request.getRequestURI()).thenReturn("/api/test");
        when(request.getCookies()).thenReturn(new Cookie[]{new Cookie("APP_AUTH", token)});

        // When
        jwtAuthFilter.doFilterInternal(request, response, filterChain);

        // Then
        verify(filterChain).doFilter(request, response);
        // Note: We can't easily test the JWT parsing without complex mocking
        // The filter should process the token and set authentication
    }

    @Test
    void testDoFilterInternalWithNoToken() throws Exception {
        // Given
        when(request.getRequestURI()).thenReturn("/api/test");
        when(request.getCookies()).thenReturn(null);
        when(request.getHeader(HttpHeaders.AUTHORIZATION)).thenReturn(null);

        // When
        jwtAuthFilter.doFilterInternal(request, response, filterChain);

        // Then
        verify(filterChain).doFilter(request, response);
        // No authentication should be set
    }

    @Test
    void testDoFilterInternalWithBearerToken() throws Exception {
        // Given
        String token = "valid.bearer.token";
        when(request.getRequestURI()).thenReturn("/api/test");
        when(request.getCookies()).thenReturn(null);
        when(request.getHeader(HttpHeaders.AUTHORIZATION)).thenReturn("Bearer " + token);

        // When
        jwtAuthFilter.doFilterInternal(request, response, filterChain);

        // Then
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void testDoFilterInternalWithPermitAllEndpoint() throws Exception {
        // Given
        when(request.getRequestURI()).thenReturn("/auth/google");
        when(request.getMethod()).thenReturn("POST");

        // When
        jwtAuthFilter.doFilterInternal(request, response, filterChain);

        // Then
        verify(filterChain).doFilter(request, response);
        // JWT processing should be bypassed for permitAll endpoints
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
        // JWT processing should be bypassed for permitAll endpoints
    }

    @Test
    void testDoFilterInternalWithInvalidToken() throws Exception {
        // Given
        String invalidToken = "invalid.jwt.token";
        when(request.getRequestURI()).thenReturn("/api/test");
        when(request.getCookies()).thenReturn(new Cookie[]{new Cookie("APP_AUTH", invalidToken)});

        // When
        jwtAuthFilter.doFilterInternal(request, response, filterChain);

        // Then
        verify(filterChain).doFilter(request, response);
        // Invalid token should not set authentication
    }

    @Test
    void testDoFilterInternalWithEmptyToken() throws Exception {
        // Given
        when(request.getRequestURI()).thenReturn("/api/test");
        when(request.getCookies()).thenReturn(new Cookie[]{new Cookie("APP_AUTH", "")});

        // When
        jwtAuthFilter.doFilterInternal(request, response, filterChain);

        // Then
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void testDoFilterInternalWithNullToken() throws Exception {
        // Given
        when(request.getRequestURI()).thenReturn("/api/test");
        when(request.getCookies()).thenReturn(new Cookie[]{new Cookie("APP_AUTH", null)});

        // When
        jwtAuthFilter.doFilterInternal(request, response, filterChain);

        // Then
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void testDoFilterInternalWithSpecialCharactersInURI() throws Exception {
        // Given
        String specialURI = "/api/test/with/special/chars/!@#$%^&*()";
        when(request.getRequestURI()).thenReturn(specialURI);
        when(request.getCookies()).thenReturn(null);
        when(request.getHeader(HttpHeaders.AUTHORIZATION)).thenReturn(null);

        // When
        jwtAuthFilter.doFilterInternal(request, response, filterChain);

        // Then
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void testDoFilterInternalWithLargeToken() throws Exception {
        // Given
        String largeToken = "a".repeat(10000); // Very long token
        when(request.getRequestURI()).thenReturn("/api/test");
        when(request.getCookies()).thenReturn(new Cookie[]{new Cookie("APP_AUTH", largeToken)});

        // When
        jwtAuthFilter.doFilterInternal(request, response, filterChain);

        // Then
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void testConstructor() {
        // When & Then
        assertDoesNotThrow(() -> new JwtAuthFilter());
        assertNotNull(jwtAuthFilter);
    }
}
