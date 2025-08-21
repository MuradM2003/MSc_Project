package com.example.backend.security;

import com.example.backend.model.User;
import com.example.backend.repository.UserRepository;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.util.ReflectionTestUtils;

import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    private MockHttpServletResponse response;
    private AuthService authService;
    private String jwtSecret;

    @BeforeEach
    void setUp() {
        authService = new AuthService(userRepository);
        response = new MockHttpServletResponse();
        
        jwtSecret = "test-secret-key-for-jwt-signing-that-is-long-enough";
        
        // Set required properties using ReflectionTestUtils
        ReflectionTestUtils.setField(authService, "googleClientId", "test-client-id");
        ReflectionTestUtils.setField(authService, "jwtSecret", jwtSecret);
        ReflectionTestUtils.setField(authService, "jwtExpSeconds", 3600L);
        ReflectionTestUtils.setField(authService, "cookieName", "APP_AUTH");
        ReflectionTestUtils.setField(authService, "cookieSecure", false);
    }

    @Test
    void testConstructor() {
        // When & Then
        assertDoesNotThrow(() -> new AuthService(userRepository));
        assertNotNull(authService);
    }

    @Test
    void testLogout() {
        // Given
        MockHttpServletResponse logoutResponse = new MockHttpServletResponse();

        // When
        authService.logout(logoutResponse);

        // Then
        assertNotNull(logoutResponse.getCookies());
        assertTrue(logoutResponse.getCookies().length > 0);
        assertEquals("APP_AUTH", logoutResponse.getCookies()[0].getName());
        assertEquals("", logoutResponse.getCookies()[0].getValue());
        assertEquals(0, logoutResponse.getCookies()[0].getMaxAge());
    }

    @Test
    void testGetUserFromTokenWithValidToken() throws Exception {
        // Given
        Long userId = 1L;
        String email = "test@example.com";
        String name = "Test User";
        
        // Create a valid JWT token
        SecretKeySpec key = new SecretKeySpec(jwtSecret.getBytes(StandardCharsets.UTF_8), SignatureAlgorithm.HS256.getJcaName());
        String token = Jwts.builder()
                .setSubject(String.valueOf(userId))
                .claim("email", email)
                .claim("name", name)
                .setIssuedAt(Date.from(Instant.now()))
                .setExpiration(Date.from(Instant.now().plusSeconds(3600)))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
        
        User user = User.builder()
                .id(userId)
                .email(email)
                .username(name)
                .build();
        
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        // When
        User result = authService.getUserFromToken(token);

        // Then
        assertNotNull(result);
        assertEquals(userId, result.getId());
        assertEquals(email, result.getEmail());
        assertEquals(name, result.getUsername());
        verify(userRepository).findById(userId);
    }

    @Test
    void testGetUserFromTokenWithInvalidToken() {
        // Given
        String token = "invalid.jwt.token";

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            authService.getUserFromToken(token);
        });
    }

    @Test
    void testGetUserFromTokenWithUserNotFound() throws Exception {
        // Given
        Long userId = 999L;
        
        // Create a valid JWT token
        SecretKeySpec key = new SecretKeySpec(jwtSecret.getBytes(StandardCharsets.UTF_8), SignatureAlgorithm.HS256.getJcaName());
        String token = Jwts.builder()
                .setSubject(String.valueOf(userId))
                .claim("email", "test@example.com")
                .claim("name", "Test User")
                .setIssuedAt(Date.from(Instant.now()))
                .setExpiration(Date.from(Instant.now().plusSeconds(3600)))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
        
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            authService.getUserFromToken(token);
        });
        
        verify(userRepository).findById(userId);
    }

    @Test
    void testGetUserFromTokenWithNullToken() {
        // Given
        String token = null;

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            authService.getUserFromToken(token);
        });
    }

    @Test
    void testGetUserFromTokenWithEmptyToken() {
        // Given
        String token = "";

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            authService.getUserFromToken(token);
        });
    }

    @Test
    void testGetUserFromTokenWithExpiredToken() throws Exception {
        // Given
        Long userId = 1L;
        
        // Create an expired JWT token
        SecretKeySpec key = new SecretKeySpec(jwtSecret.getBytes(StandardCharsets.UTF_8), SignatureAlgorithm.HS256.getJcaName());
        String token = Jwts.builder()
                .setSubject(String.valueOf(userId))
                .claim("email", "test@example.com")
                .claim("name", "Test User")
                .setIssuedAt(Date.from(Instant.now().minusSeconds(7200))) // 2 hours ago
                .setExpiration(Date.from(Instant.now().minusSeconds(3600))) // 1 hour ago
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            authService.getUserFromToken(token);
        });
    }

    @Test
    void testGetUserFromTokenWithInvalidUserId() throws Exception {
        // Given
        String invalidUserId = "not-a-number";
        
        // Create a JWT token with invalid user ID
        SecretKeySpec key = new SecretKeySpec(jwtSecret.getBytes(StandardCharsets.UTF_8), SignatureAlgorithm.HS256.getJcaName());
        String token = Jwts.builder()
                .setSubject(invalidUserId)
                .claim("email", "test@example.com")
                .claim("name", "Test User")
                .setIssuedAt(Date.from(Instant.now()))
                .setExpiration(Date.from(Instant.now().plusSeconds(3600)))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            authService.getUserFromToken(token);
        });
    }

    @Test
    void testVerifyGoogleAndLoginThrowsException() {
        // Given
        String idToken = "invalid.token";

        // When & Then
        // This method makes real HTTP calls to Google, so it will fail in unit tests
        assertThrows(Exception.class, () -> {
            authService.verifyGoogleAndLogin(idToken, response);
        });
    }

    @Test
    void testVerifyGoogleAndLoginWithNullToken() {
        // Given
        String idToken = null;

        // When & Then
        assertThrows(Exception.class, () -> {
            authService.verifyGoogleAndLogin(idToken, response);
        });
    }

    @Test
    void testVerifyGoogleAndLoginWithEmptyToken() {
        // Given
        String idToken = "";

        // When & Then
        assertThrows(Exception.class, () -> {
            authService.verifyGoogleAndLogin(idToken, response);
        });
    }
}
