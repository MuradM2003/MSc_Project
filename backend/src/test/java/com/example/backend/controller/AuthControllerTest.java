package com.example.backend.controller;

import com.example.backend.dto.GoogleAuthRequestDTO;
import com.example.backend.dto.MeResponseDTO;
import com.example.backend.model.User;
import com.example.backend.security.AuthService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private AuthService authService;

    private AuthController authController;
    private MockHttpServletResponse response;

    @BeforeEach
    void setUp() {
        authController = new AuthController(authService);
        response = new MockHttpServletResponse();
    }

    @Test
    void testLoginSuccess() throws Exception {
        // Given
        GoogleAuthRequestDTO request = new GoogleAuthRequestDTO("valid.token");
        User mockUser = User.builder()
                .id(1L)
                .email("test@example.com")
                .username("Test User")
                .build();

        when(authService.verifyGoogleAndLogin(eq("valid.token"), any(HttpServletResponse.class)))
                .thenReturn(mockUser);

        // When
        ResponseEntity<MeResponseDTO> response = authController.login(request, this.response);

        // Then
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals(1L, response.getBody().id());
        assertEquals("test@example.com", response.getBody().email());
        assertEquals("Test User", response.getBody().username());
        verify(authService).verifyGoogleAndLogin(eq("valid.token"), eq(this.response));
    }

    @Test
    void testLoginWithException() throws Exception {
        // Given
        GoogleAuthRequestDTO request = new GoogleAuthRequestDTO("invalid.token");
        when(authService.verifyGoogleAndLogin(eq("invalid.token"), any(HttpServletResponse.class)))
                .thenThrow(new RuntimeException("Invalid token"));

        // When
        ResponseEntity<MeResponseDTO> response = authController.login(request, this.response);

        // Then
        assertEquals(500, response.getStatusCodeValue());
        assertNull(response.getBody());
        verify(authService).verifyGoogleAndLogin(eq("invalid.token"), eq(this.response));
    }

    @Test
    void testLoginWithNullToken() throws Exception {
        // Given
        GoogleAuthRequestDTO request = new GoogleAuthRequestDTO(null);
        when(authService.verifyGoogleAndLogin(eq(null), any(HttpServletResponse.class)))
                .thenThrow(new RuntimeException("Null token"));

        // When
        ResponseEntity<MeResponseDTO> response = authController.login(request, this.response);

        // Then
        assertEquals(500, response.getStatusCodeValue());
        assertNull(response.getBody());
        verify(authService).verifyGoogleAndLogin(eq(null), eq(this.response));
    }

    @Test
    void testLoginWithEmptyToken() throws Exception {
        // Given
        GoogleAuthRequestDTO request = new GoogleAuthRequestDTO("");
        when(authService.verifyGoogleAndLogin(eq(""), any(HttpServletResponse.class)))
                .thenThrow(new RuntimeException("Empty token"));

        // When
        ResponseEntity<MeResponseDTO> response = authController.login(request, this.response);

        // Then
        assertEquals(500, response.getStatusCodeValue());
        assertNull(response.getBody());
        verify(authService).verifyGoogleAndLogin(eq(""), eq(this.response));
    }

    @Test
    void testLoginWithExpiredToken() throws Exception {
        // Given
        GoogleAuthRequestDTO request = new GoogleAuthRequestDTO("expired.token");
        when(authService.verifyGoogleAndLogin(eq("expired.token"), any(HttpServletResponse.class)))
                .thenThrow(new RuntimeException("Expired token"));

        // When
        ResponseEntity<MeResponseDTO> response = authController.login(request, this.response);

        // Then
        assertEquals(500, response.getStatusCodeValue());
        assertNull(response.getBody());
        verify(authService).verifyGoogleAndLogin(eq("expired.token"), eq(this.response));
    }

    @Test
    void testLoginWithMissingEmail() throws Exception {
        // Given
        GoogleAuthRequestDTO request = new GoogleAuthRequestDTO("no.email.token");
        when(authService.verifyGoogleAndLogin(eq("no.email.token"), any(HttpServletResponse.class)))
                .thenThrow(new RuntimeException("Missing email"));

        // When
        ResponseEntity<MeResponseDTO> response = authController.login(request, this.response);

        // Then
        assertEquals(500, response.getStatusCodeValue());
        assertNull(response.getBody());
        verify(authService).verifyGoogleAndLogin(eq("no.email.token"), eq(this.response));
    }

    @Test
    void testLogout() {
        // Given
        HttpServletResponse response = new MockHttpServletResponse();
        
        // When
        ResponseEntity<Void> result = authController.logout(response);
        
        // Then
        assertNotNull(result);
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertNull(result.getBody());
        
        verify(authService).logout(response);
    }

    @Test
    void testGetCurrentUserWithValidToken() throws Exception {
        // Given
        String validToken = "valid.jwt.token";
        Long userId = 1L;
        
        User mockUser = User.builder()
                .id(userId)
                .email("test@example.com")
                .username("Test User")
                .build();
        
        when(authService.getUserFromToken(validToken)).thenReturn(mockUser);
        
        // When
        ResponseEntity<MeResponseDTO> result = authController.getCurrentUser(validToken);
        
        // Then
        assertNotNull(result);
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertNotNull(result.getBody());
        
        MeResponseDTO responseBody = result.getBody();
        assertEquals(mockUser.getId(), responseBody.id());
        assertEquals(mockUser.getEmail(), responseBody.email());
        assertEquals(mockUser.getUsername(), responseBody.username());
        
        verify(authService).getUserFromToken(validToken);
    }

    @Test
    void testGetCurrentUserWithNoToken() throws Exception {
        // Given
        String token = null;
        
        // When
        ResponseEntity<MeResponseDTO> result = authController.getCurrentUser(token);
        
        // Then
        assertNotNull(result);
        assertEquals(HttpStatus.UNAUTHORIZED, result.getStatusCode());
        assertNull(result.getBody());
        
        verify(authService, never()).getUserFromToken(any());
    }

    @Test
    void testGetCurrentUserWithEmptyToken() throws Exception {
        // Given
        String token = "";
        
        when(authService.getUserFromToken(token))
                .thenThrow(new RuntimeException("Invalid token"));
        
        // When
        ResponseEntity<MeResponseDTO> result = authController.getCurrentUser(token);
        
        // Then
        assertNotNull(result);
        assertEquals(HttpStatus.UNAUTHORIZED, result.getStatusCode());
        assertNull(result.getBody());
        
        verify(authService).getUserFromToken(token);
    }

    @Test
    void testGetCurrentUserWithInvalidToken() throws Exception {
        // Given
        String invalidToken = "invalid.jwt.token";
        
        when(authService.getUserFromToken(invalidToken))
                .thenThrow(new RuntimeException("Invalid token"));
        
        // When
        ResponseEntity<MeResponseDTO> result = authController.getCurrentUser(invalidToken);
        
        // Then
        assertNotNull(result);
        assertEquals(HttpStatus.UNAUTHORIZED, result.getStatusCode());
        assertNull(result.getBody());
        
        verify(authService).getUserFromToken(invalidToken);
    }

    @Test
    void testGetCurrentUserWithExpiredToken() throws Exception {
        // Given
        String expiredToken = "expired.jwt.token";
        
        when(authService.getUserFromToken(expiredToken))
                .thenThrow(new RuntimeException("Token expired"));
        
        // When
        ResponseEntity<MeResponseDTO> result = authController.getCurrentUser(expiredToken);
        
        // Then
        assertNotNull(result);
        assertEquals(HttpStatus.UNAUTHORIZED, result.getStatusCode());
        assertNull(result.getBody());
        
        verify(authService).getUserFromToken(expiredToken);
    }

    @Test
    void testGetCurrentUserWithUserNotFound() throws Exception {
        // Given
        String validToken = "valid.jwt.token";
        
        when(authService.getUserFromToken(validToken))
                .thenThrow(new RuntimeException("User not found"));
        
        // When
        ResponseEntity<MeResponseDTO> result = authController.getCurrentUser(validToken);
        
        // Then
        assertNotNull(result);
        assertEquals(HttpStatus.UNAUTHORIZED, result.getStatusCode());
        assertNull(result.getBody());
        
        verify(authService).getUserFromToken(validToken);
    }

    @Test
    void testConstructor() {
        // Given & When
        AuthController controller = new AuthController(authService);
        
        // Then
        assertNotNull(controller);
        // Verify the field was set correctly using reflection
        AuthService service = (AuthService) getFieldValue(controller, "authService");
        assertEquals(authService, service);
    }

    @Test
    void testLoginWithDifferentUserData() throws Exception {
        // Given
        String idToken = "valid.google.token";
        GoogleAuthRequestDTO request = new GoogleAuthRequestDTO(idToken);
        
        User mockUser = User.builder()
                .id(999L)
                .email("different@example.com")
                .username("Different User")
                .build();
        
        when(authService.verifyGoogleAndLogin(eq("valid.google.token"), any(HttpServletResponse.class)))
                .thenReturn(mockUser);
        
        // When
        ResponseEntity<MeResponseDTO> result = authController.login(request, response);
        
        // Then
        assertNotNull(result);
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertNotNull(result.getBody());
        
        MeResponseDTO responseBody = result.getBody();
        assertEquals(999L, responseBody.id());
        assertEquals("different@example.com", responseBody.email());
        assertEquals("Different User", responseBody.username());
        
        verify(authService).verifyGoogleAndLogin(eq("valid.google.token"), eq(response));
    }

    @Test
    void testLoginWithSpecialCharactersInUsername() throws Exception {
        // Given
        String idToken = "valid.google.token";
        GoogleAuthRequestDTO request = new GoogleAuthRequestDTO(idToken);
        
        User mockUser = User.builder()
                .id(1L)
                .email("test@example.com")
                .username("Test User with Special Chars: !@#$%^&*()")
                .build();
        
        when(authService.verifyGoogleAndLogin(eq("valid.google.token"), any(HttpServletResponse.class)))
                .thenReturn(mockUser);
        
        // When
        ResponseEntity<MeResponseDTO> result = authController.login(request, response);
        
        // Then
        assertNotNull(result);
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertNotNull(result.getBody());
        
        MeResponseDTO responseBody = result.getBody();
        assertEquals("Test User with Special Chars: !@#$%^&*()", responseBody.username());
        
        verify(authService).verifyGoogleAndLogin(eq("valid.google.token"), eq(response));
    }

    @Test
    void testGetCurrentUserWithDifferentUserData() throws Exception {
        // Given
        String token = "valid.token";
        User mockUser = User.builder()
                .id(2L)
                .email("another@example.com")
                .username("Another User")
                .build();

        when(authService.getUserFromToken(token)).thenReturn(mockUser);

        // When
        ResponseEntity<MeResponseDTO> response = authController.getCurrentUser(token);

        // Then
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals(2L, response.getBody().id());
        assertEquals("another@example.com", response.getBody().email());
        assertEquals("Another User", response.getBody().username());
        verify(authService).getUserFromToken(token);
    }

    @Test
    void testGetCurrentUserWithSpecialCharacters() throws Exception {
        // Given
        String token = "valid.token";
        User mockUser = User.builder()
                .id(3L)
                .email("test+special@example.com")
                .username("José María O'Connor-Smith")
                .build();

        when(authService.getUserFromToken(token)).thenReturn(mockUser);

        // When
        ResponseEntity<MeResponseDTO> response = authController.getCurrentUser(token);

        // Then
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals(3L, response.getBody().id());
        assertEquals("test+special@example.com", response.getBody().email());
        assertEquals("José María O'Connor-Smith", response.getBody().username());
        verify(authService).getUserFromToken(token);
    }

    // Helper method to get field value using reflection
    private Object getFieldValue(Object obj, String fieldName) {
        try {
            java.lang.reflect.Field field = obj.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            return field.get(obj);
        } catch (Exception e) {
            throw new RuntimeException("Failed to get field value", e);
        }
    }
}
