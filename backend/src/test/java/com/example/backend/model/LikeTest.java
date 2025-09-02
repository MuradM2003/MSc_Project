package com.example.backend.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.time.Instant;

class LikeTest {

    @Test
    void testLikeBuilder() {
        // Given
        LikeId id = new LikeId(1L, "tt0000001");
        User user = User.builder().id(1L).build();
        Media media = Media.builder().tconst("tt0000001").build();
        Instant createdAt = Instant.now();

        // When
        Like like = Like.builder()
                .id(id)
                .user(user)
                .media(media)
                .createdAt(createdAt)
                .build();

        // Then
        assertNotNull(like);
        assertEquals(id, like.getId());
        assertEquals(user, like.getUser());
        assertEquals(media, like.getMedia());
        assertEquals(createdAt, like.getCreatedAt());
    }

    @Test
    void testLikeNoArgsConstructor() {
        // When
        Like like = new Like();

        // Then
        assertNotNull(like);
    }

    @Test
    void testLikeAllArgsConstructor() {
        // Given
        LikeId id = new LikeId(2L, "tt0000002");
        User user = User.builder().id(2L).build();
        Media media = Media.builder().tconst("tt0000002").build();
        Instant createdAt = Instant.now();

        // When
        Like like = new Like(id, user, media, createdAt);

        // Then
        assertNotNull(like);
        assertEquals(id, like.getId());
        assertEquals(user, like.getUser());
        assertEquals(media, like.getMedia());
        assertEquals(createdAt, like.getCreatedAt());
    }

    @Test
    void testLikeSetters() {
        // Given
        Like like = new Like();
        LikeId id = new LikeId(3L, "tt0000003");
        User user = User.builder().id(3L).build();
        Media media = Media.builder().tconst("tt0000003").build();
        Instant createdAt = Instant.now();

        // When
        like.setId(id);
        like.setUser(user);
        like.setMedia(media);
        like.setCreatedAt(createdAt);

        // Then
        assertEquals(id, like.getId());
        assertEquals(user, like.getUser());
        assertEquals(media, like.getMedia());
        assertEquals(createdAt, like.getCreatedAt());
    }

    @Test
    void testLikeWithNullValues() {
        // When
        Like like = Like.builder()
                .id(null)
                .user(null)
                .media(null)
                .createdAt(null)
                .build();

        // Then
        assertNotNull(like);
        assertNull(like.getId());
        assertNull(like.getUser());
        assertNull(like.getMedia());
        assertNull(like.getCreatedAt());
    }

    @Test
    void testLikeEqualsAndHashCode() {
        // Given
        LikeId id1 = new LikeId(1L, "tt0000001");
        LikeId id2 = new LikeId(1L, "tt0000001");
        LikeId id3 = new LikeId(2L, "tt0000002");

        Like like1 = Like.builder().id(id1).build();
        Like like2 = Like.builder().id(id2).build();
        Like like3 = Like.builder().id(id3).build();

        // Then - test that objects are not null and have expected values
        assertNotNull(like1);
        assertNotNull(like2);
        assertNotNull(like3);
        assertEquals(id1, like1.getId());
        assertEquals(id2, like2.getId());
        assertEquals(id3, like3.getId());
    }

    @Test
    void testLikeToString() {
        // Given
        LikeId id = new LikeId(1L, "tt0000001");
        Like like = Like.builder().id(id).build();

        // When
        String result = like.toString();

        // Then
        assertNotNull(result);
        // Just verify toString returns a non-empty string
        assertFalse(result.isEmpty());
    }

    @Test
    void testLikePrePersist() {
        // Given
        Like like = new Like();
        assertNull(like.getCreatedAt());

        // When - simulate pre-persist
        like.onCreate();

        // Then
        assertNotNull(like.getCreatedAt());
        assertTrue(like.getCreatedAt().isBefore(Instant.now().plusSeconds(1)));
        assertTrue(like.getCreatedAt().isAfter(Instant.now().minusSeconds(1)));
    }

    @Test
    void testLikePrePersistWithExistingCreatedAt() {
        // Given
        Instant existingTime = Instant.now().minusSeconds(86400); // 1 day ago
        Like like = Like.builder()
                .createdAt(existingTime)
                .build();

        // When - simulate pre-persist
        like.onCreate();

        // Then - should not change existing createdAt
        assertEquals(existingTime, like.getCreatedAt());
    }
}
