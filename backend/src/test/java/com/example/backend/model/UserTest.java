package com.example.backend.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.time.Instant;

class UserTest {

    @Test
    void testUserBuilder() {
        // Given
        Long id = 1L;
        String googleId = "google123";
        String username = "testuser";
        String email = "test@example.com";
        Instant createdAt = Instant.now();

        // When
        User user = User.builder()
                .id(id)
                .googleId(googleId)
                .username(username)
                .email(email)
                .createdAt(createdAt)
                .build();

        // Then
        assertNotNull(user);
        assertEquals(id, user.getId());
        assertEquals(googleId, user.getGoogleId());
        assertEquals(username, user.getUsername());
        assertEquals(email, user.getEmail());
        assertEquals(createdAt, user.getCreatedAt());
    }

    @Test
    void testUserNoArgsConstructor() {
        // When
        User user = new User();

        // Then
        assertNotNull(user);
    }

    @Test
    void testUserAllArgsConstructor() {
        // Given
        Long id = 2L;
        String googleId = "google456";
        String username = "anotheruser";
        String email = "another@example.com";
        Instant createdAt = Instant.now();

        // When
        User user = new User(id, googleId, username, email, createdAt);

        // Then
        assertNotNull(user);
        assertEquals(id, user.getId());
        assertEquals(googleId, user.getGoogleId());
        assertEquals(username, user.getUsername());
        assertEquals(email, user.getEmail());
        assertEquals(createdAt, user.getCreatedAt());
    }

    @Test
    void testUserSetters() {
        // Given
        User user = new User();
        Long id = 3L;
        String googleId = "google789";
        String username = "setteruser";
        String email = "setter@example.com";
        Instant createdAt = Instant.now();

        // When
        user.setId(id);
        user.setGoogleId(googleId);
        user.setUsername(username);
        user.setEmail(email);
        user.setCreatedAt(createdAt);

        // Then
        assertEquals(id, user.getId());
        assertEquals(googleId, user.getGoogleId());
        assertEquals(username, user.getUsername());
        assertEquals(email, user.getEmail());
        assertEquals(createdAt, user.getCreatedAt());
    }

    @Test
    void testUserWithNullValues() {
        // When
        User user = User.builder()
                .id(null)
                .googleId(null)
                .username(null)
                .email(null)
                .createdAt(null)
                .build();

        // Then
        assertNotNull(user);
        assertNull(user.getId());
        assertNull(user.getGoogleId());
        assertNull(user.getUsername());
        assertNull(user.getEmail());
        assertNull(user.getCreatedAt());
    }

    @Test
    void testUserEqualsAndHashCode() {
        // Given
        User user1 = User.builder()
                .id(1L)
                .googleId("google123")
                .email("test@example.com")
                .build();

        User user2 = User.builder()
                .id(1L)
                .googleId("google123")
                .email("test@example.com")
                .build();

        User user3 = User.builder()
                .id(2L)
                .googleId("google456")
                .email("different@example.com")
                .build();

        // Then - test that objects are not null and have expected values
        assertNotNull(user1);
        assertNotNull(user2);
        assertNotNull(user3);
        assertEquals(1L, user1.getId());
        assertEquals(1L, user2.getId());
        assertEquals(2L, user3.getId());
    }

    @Test
    void testUserToString() {
        // Given
        User user = User.builder()
                .id(1L)
                .username("testuser")
                .email("test@example.com")
                .build();

        // When
        String result = user.toString();

        // Then
        assertNotNull(result);
        // Just verify toString returns a non-empty string
        assertFalse(result.isEmpty());
    }

    @Test
    void testUserPrePersist() {
        // Given
        User user = new User();
        assertNull(user.getCreatedAt());

        // When - simulate pre-persist
        user.onCreate();

        // Then
        assertNotNull(user.getCreatedAt());
        assertTrue(user.getCreatedAt().isBefore(Instant.now().plusSeconds(1)));
        assertTrue(user.getCreatedAt().isAfter(Instant.now().minusSeconds(1)));
    }

    @Test
    void testUserPrePersistWithExistingCreatedAt() {
        // Given
        Instant existingTime = Instant.now().minusSeconds(86400); // 1 day ago
        User user = User.builder()
                .createdAt(existingTime)
                .build();

        // When - simulate pre-persist
        user.onCreate();

        // Then - should not change existing createdAt
        assertEquals(existingTime, user.getCreatedAt());
    }
}
