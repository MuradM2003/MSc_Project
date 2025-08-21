package com.example.backend.controller;

import com.example.backend.dto.MeResponseDTO;
import com.example.backend.model.User;
import com.example.backend.repository.UserRepository;
import com.example.backend.util.AuthUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    @Mock
    private UserRepository userRepository;

    private UserController userController;

    @BeforeEach
    void setUp() {
        userController = new UserController(userRepository);
    }

    @Test
    void testGetCurrentUserSuccess() {
        // Given
        Long userId = 1L;
        User mockUser = User.builder()
                .id(userId)
                .email("test@example.com")
                .username("Test User")
                .build();
        
        try (MockedStatic<AuthUser> authUserMock = mockStatic(AuthUser.class)) {
            authUserMock.when(AuthUser::id).thenReturn(userId);
            when(userRepository.findById(userId)).thenReturn(Optional.of(mockUser));
            
            // When
            ResponseEntity<MeResponseDTO> result = userController.getCurrentUser();
            
            // Then
            assertNotNull(result);
            assertEquals(HttpStatus.OK, result.getStatusCode());
            assertNotNull(result.getBody());
            
            MeResponseDTO responseBody = result.getBody();
            assertEquals(mockUser.getId(), responseBody.id());
            assertEquals(mockUser.getEmail(), responseBody.email());
            assertEquals(mockUser.getUsername(), responseBody.username());
            
            verify(userRepository).findById(userId);
        }
    }

    @Test
    void testGetCurrentUserWithDifferentUser() {
        // Given
        Long userId = 999L;
        User mockUser = User.builder()
                .id(userId)
                .email("different@example.com")
                .username("Different User")
                .build();
        
        try (MockedStatic<AuthUser> authUserMock = mockStatic(AuthUser.class)) {
            authUserMock.when(AuthUser::id).thenReturn(userId);
            when(userRepository.findById(userId)).thenReturn(Optional.of(mockUser));
            
            // When
            ResponseEntity<MeResponseDTO> result = userController.getCurrentUser();
            
            // Then
            assertNotNull(result);
            assertEquals(HttpStatus.OK, result.getStatusCode());
            assertNotNull(result.getBody());
            
            MeResponseDTO responseBody = result.getBody();
            assertEquals(999L, responseBody.id());
            assertEquals("different@example.com", responseBody.email());
            assertEquals("Different User", responseBody.username());
            
            verify(userRepository).findById(userId);
        }
    }

    @Test
    void testGetCurrentUserWithSpecialCharactersInUsername() {
        // Given
        Long userId = 1L;
        User mockUser = User.builder()
                .id(userId)
                .email("test@example.com")
                .username("User with Special Chars: !@#$%^&*()")
                .build();
        
        try (MockedStatic<AuthUser> authUserMock = mockStatic(AuthUser.class)) {
            authUserMock.when(AuthUser::id).thenReturn(userId);
            when(userRepository.findById(userId)).thenReturn(Optional.of(mockUser));
            
            // When
            ResponseEntity<MeResponseDTO> result = userController.getCurrentUser();
            
            // Then
            assertNotNull(result);
            assertEquals(HttpStatus.OK, result.getStatusCode());
            assertNotNull(result.getBody());
            
            MeResponseDTO responseBody = result.getBody();
            assertEquals("User with Special Chars: !@#$%^&*()", responseBody.username());
            
            verify(userRepository).findById(userId);
        }
    }

    @Test
    void testGetCurrentUserWithNullUserId() {
        // Given
        try (MockedStatic<AuthUser> authUserMock = mockStatic(AuthUser.class)) {
            authUserMock.when(AuthUser::id).thenReturn(null);
            
            // When
            ResponseEntity<MeResponseDTO> result = userController.getCurrentUser();
            
            // Then
            assertNotNull(result);
            assertEquals(HttpStatus.UNAUTHORIZED, result.getStatusCode());
            assertNull(result.getBody());
            
            verify(userRepository, never()).findById(any());
        }
    }

    @Test
    void testGetCurrentUserWithUserNotFound() {
        // Given
        Long userId = 999L;
        
        try (MockedStatic<AuthUser> authUserMock = mockStatic(AuthUser.class)) {
            authUserMock.when(AuthUser::id).thenReturn(userId);
            when(userRepository.findById(userId)).thenReturn(Optional.empty());
            
            // When & Then
            assertThrows(RuntimeException.class, () -> {
                userController.getCurrentUser();
            });
            
            verify(userRepository).findById(userId);
        }
    }

    @Test
    void testGetCurrentUserWithRepositoryException() {
        // Given
        Long userId = 1L;
        
        try (MockedStatic<AuthUser> authUserMock = mockStatic(AuthUser.class)) {
            authUserMock.when(AuthUser::id).thenReturn(userId);
            when(userRepository.findById(userId))
                    .thenThrow(new RuntimeException("Database error"));
            
            // When & Then
            assertThrows(RuntimeException.class, () -> {
                userController.getCurrentUser();
            });
            
            verify(userRepository).findById(userId);
        }
    }

    @Test
    void testConstructor() {
        // Given & When
        UserController controller = new UserController(userRepository);
        
        // Then
        assertNotNull(controller);
        // Verify the field was set correctly using reflection
        UserRepository repo = (UserRepository) getFieldValue(controller, "userRepository");
        assertEquals(userRepository, repo);
    }

    @Test
    void testGetCurrentUserWithZeroUserId() {
        // Given
        Long userId = 0L;
        User mockUser = User.builder()
                .id(userId)
                .email("zero@example.com")
                .username("Zero User")
                .build();
        
        try (MockedStatic<AuthUser> authUserMock = mockStatic(AuthUser.class)) {
            authUserMock.when(AuthUser::id).thenReturn(userId);
            when(userRepository.findById(userId)).thenReturn(Optional.of(mockUser));
            
            // When
            ResponseEntity<MeResponseDTO> result = userController.getCurrentUser();
            
            // Then
            assertNotNull(result);
            assertEquals(HttpStatus.OK, result.getStatusCode());
            assertNotNull(result.getBody());
            
            MeResponseDTO responseBody = result.getBody();
            assertEquals(0L, responseBody.id());
            assertEquals("zero@example.com", responseBody.email());
            assertEquals("Zero User", responseBody.username());
            
            verify(userRepository).findById(userId);
        }
    }

    @Test
    void testGetCurrentUserWithNegativeUserId() {
        // Given
        Long userId = -1L;
        
        try (MockedStatic<AuthUser> authUserMock = mockStatic(AuthUser.class)) {
            authUserMock.when(AuthUser::id).thenReturn(userId);
            when(userRepository.findById(userId)).thenReturn(Optional.empty());
            
            // When & Then
            assertThrows(RuntimeException.class, () -> {
                userController.getCurrentUser();
            });
            
            verify(userRepository).findById(userId);
        }
    }

    @Test
    void testGetCurrentUserWithVeryLargeUserId() {
        // Given
        Long userId = Long.MAX_VALUE;
        User mockUser = User.builder()
                .id(userId)
                .email("large@example.com")
                .username("Large User")
                .build();
        
        try (MockedStatic<AuthUser> authUserMock = mockStatic(AuthUser.class)) {
            authUserMock.when(AuthUser::id).thenReturn(userId);
            when(userRepository.findById(userId)).thenReturn(Optional.of(mockUser));
            
            // When
            ResponseEntity<MeResponseDTO> result = userController.getCurrentUser();
            
            // Then
            assertNotNull(result);
            assertEquals(HttpStatus.OK, result.getStatusCode());
            assertNotNull(result.getBody());
            
            MeResponseDTO responseBody = result.getBody();
            assertEquals(Long.MAX_VALUE, responseBody.id());
            assertEquals("large@example.com", responseBody.email());
            assertEquals("Large User", responseBody.username());
            
            verify(userRepository).findById(userId);
        }
    }

    @Test
    void testGetCurrentUserWithEmptyUsername() {
        // Given
        Long userId = 1L;
        User mockUser = User.builder()
                .id(userId)
                .email("test@example.com")
                .username("")
                .build();
        
        try (MockedStatic<AuthUser> authUserMock = mockStatic(AuthUser.class)) {
            authUserMock.when(AuthUser::id).thenReturn(userId);
            when(userRepository.findById(userId)).thenReturn(Optional.of(mockUser));
            
            // When
            ResponseEntity<MeResponseDTO> result = userController.getCurrentUser();
            
            // Then
            assertNotNull(result);
            assertEquals(HttpStatus.OK, result.getStatusCode());
            assertNotNull(result.getBody());
            
            MeResponseDTO responseBody = result.getBody();
            assertEquals("", responseBody.username());
            
            verify(userRepository).findById(userId);
        }
    }

    @Test
    void testGetCurrentUserWithNullUsername() {
        // Given
        Long userId = 1L;
        User mockUser = User.builder()
                .id(userId)
                .email("test@example.com")
                .username(null)
                .build();
        
        try (MockedStatic<AuthUser> authUserMock = mockStatic(AuthUser.class)) {
            authUserMock.when(AuthUser::id).thenReturn(userId);
            when(userRepository.findById(userId)).thenReturn(Optional.of(mockUser));
            
            // When
            ResponseEntity<MeResponseDTO> result = userController.getCurrentUser();
            
            // Then
            assertNotNull(result);
            assertEquals(HttpStatus.OK, result.getStatusCode());
            assertNotNull(result.getBody());
            
            MeResponseDTO responseBody = result.getBody();
            assertNull(responseBody.username());
            
            verify(userRepository).findById(userId);
        }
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
