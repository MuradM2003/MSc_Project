package com.example.backend.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.context.SecurityContextImpl;
import org.springframework.security.core.userdetails.UserDetails;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthUserTest {

    @BeforeEach
    void setUp() {
        // Clear security context before each test
        SecurityContextHolder.clearContext();
    }

    @Test
    void testIdWithAuthenticatedUser() {
        // Given
        Long expectedUserId = 1L;
        Authentication authentication = mock(Authentication.class);
        SecurityContext securityContext = new SecurityContextImpl();
        
        when(authentication.getPrincipal()).thenReturn(expectedUserId);
        securityContext.setAuthentication(authentication);
        SecurityContextHolder.setContext(securityContext);
        
        // When
        Long result = AuthUser.id();
        
        // Then
        assertEquals(expectedUserId, result);
    }

    @Test
    void testIdWithStringPrincipal() {
        // Given
        Long expectedUserId = 1L;
        Authentication authentication = mock(Authentication.class);
        SecurityContext securityContext = new SecurityContextImpl();
        
        when(authentication.getPrincipal()).thenReturn(expectedUserId.toString());
        securityContext.setAuthentication(authentication);
        SecurityContextHolder.setContext(securityContext);
        
        // When
        Long result = AuthUser.id();
        
        // Then
        assertEquals(expectedUserId, result);
    }

    @Test
    void testIdWithNullAuthentication() {
        // Given
        SecurityContext securityContext = new SecurityContextImpl();
        securityContext.setAuthentication(null);
        SecurityContextHolder.setContext(securityContext);
        
        // When
        Long result = AuthUser.id();
        
        // Then
        assertNull(result);
    }

    @Test
    void testIdWithNullPrincipal() {
        // Given
        Authentication authentication = mock(Authentication.class);
        SecurityContext securityContext = new SecurityContextImpl();
        
        when(authentication.getPrincipal()).thenReturn(null);
        securityContext.setAuthentication(authentication);
        SecurityContextHolder.setContext(securityContext);
        
        // When
        Long result = AuthUser.id();
        
        // Then
        assertNull(result);
    }

    @Test
    void testIdWithNonStringPrincipal() {
        // Given
        Authentication authentication = mock(Authentication.class);
        SecurityContext securityContext = new SecurityContextImpl();
        
        when(authentication.getPrincipal()).thenReturn(123); // Non-string principal
        securityContext.setAuthentication(authentication);
        SecurityContextHolder.setContext(securityContext);
        
        // When
        Long result = AuthUser.id();
        
        // Then
        assertNull(result);
    }

    @Test
    void testIdWithInvalidStringPrincipal() {
        // Given
        Authentication authentication = mock(Authentication.class);
        SecurityContext securityContext = new SecurityContextImpl();
        
        when(authentication.getPrincipal()).thenReturn("not-a-number");
        securityContext.setAuthentication(authentication);
        SecurityContextHolder.setContext(securityContext);
        
        // When & Then
        assertThrows(NumberFormatException.class, () -> {
            AuthUser.id();
        });
    }

    @Test
    void testIdWithZeroUserId() {
        // Given
        Long expectedUserId = 0L;
        Authentication authentication = mock(Authentication.class);
        SecurityContext securityContext = new SecurityContextImpl();
        
        when(authentication.getPrincipal()).thenReturn(expectedUserId);
        securityContext.setAuthentication(authentication);
        SecurityContextHolder.setContext(securityContext);
        
        // When
        Long result = AuthUser.id();
        
        // Then
        assertEquals(0L, result);
    }

    @Test
    void testIdWithNegativeUserId() {
        // Given
        Long expectedUserId = -1L;
        Authentication authentication = mock(Authentication.class);
        SecurityContext securityContext = new SecurityContextImpl();
        
        when(authentication.getPrincipal()).thenReturn(expectedUserId);
        securityContext.setAuthentication(authentication);
        SecurityContextHolder.setContext(securityContext);
        
        // When
        Long result = AuthUser.id();
        
        // Then
        assertEquals(-1L, result);
    }

    @Test
    void testIdWithLargeUserId() {
        // Given
        Long expectedUserId = Long.MAX_VALUE;
        Authentication authentication = mock(Authentication.class);
        SecurityContext securityContext = new SecurityContextImpl();
        
        when(authentication.getPrincipal()).thenReturn(expectedUserId);
        securityContext.setAuthentication(authentication);
        SecurityContextHolder.setContext(securityContext);
        
        // When
        Long result = AuthUser.id();
        
        // Then
        assertEquals(Long.MAX_VALUE, result);
    }

    @Test
    void testIdWithIntegerPrincipalDirectly() {
        // Given
        Integer expectedUserId = 1;
        Authentication authentication = mock(Authentication.class);
        SecurityContext securityContext = new SecurityContextImpl();
        
        when(authentication.getPrincipal()).thenReturn(expectedUserId);
        securityContext.setAuthentication(authentication);
        SecurityContextHolder.setContext(securityContext);
        
        // When
        Long result = AuthUser.id();
        
        // Then
        assertNull(result); // Integer is not Long or String, so should return null
    }

    @Test
    void testIdWithNullSecurityContext() {
        // Given
        SecurityContextHolder.clearContext();
        
        // When
        Long result = AuthUser.id();
        
        // Then
        // clearContext() sets an empty context, not null, so we should get null result
        assertNull(result);
    }

    @Test
    void testIdWithMultipleSecurityContextChanges() {
        // Given
        Long userId1 = 1L;
        Long userId2 = 2L;
        Authentication auth1 = mock(Authentication.class);
        Authentication auth2 = mock(Authentication.class);
        SecurityContext securityContext = new SecurityContextImpl();
        
        when(auth1.getPrincipal()).thenReturn(userId1);
        when(auth2.getPrincipal()).thenReturn(userId2);
        
        // When & Then
        securityContext.setAuthentication(auth1);
        SecurityContextHolder.setContext(securityContext);
        assertEquals(userId1, AuthUser.id());
        
        securityContext.setAuthentication(auth2);
        assertEquals(userId2, AuthUser.id());
    }
}
