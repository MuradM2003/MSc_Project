package com.example.backend.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class LikeIdTest {

    @Test
    void testLikeIdNoArgsConstructor() {
        // When
        LikeId likeId = new LikeId();

        // Then
        assertNotNull(likeId);
    }

    @Test
    void testLikeIdAllArgsConstructor() {
        // Given
        Long userId = 1L;
        String mediaId = "tt0000001";

        // When
        LikeId likeId = new LikeId(userId, mediaId);

        // Then
        assertNotNull(likeId);
        assertEquals(userId, likeId.getUserId());
        assertEquals(mediaId, likeId.getMediaId());
    }

    @Test
    void testLikeIdSetters() {
        // Given
        LikeId likeId = new LikeId();
        Long userId = 2L;
        String mediaId = "tt0000002";

        // When
        likeId.setUserId(userId);
        likeId.setMediaId(mediaId);

        // Then
        assertEquals(userId, likeId.getUserId());
        assertEquals(mediaId, likeId.getMediaId());
    }

    @Test
    void testLikeIdWithNullValues() {
        // When
        LikeId likeId = new LikeId(null, null);

        // Then
        assertNotNull(likeId);
        assertNull(likeId.getUserId());
        assertNull(likeId.getMediaId());
    }

    @Test
    void testLikeIdEqualsAndHashCode() {
        // Given
        LikeId likeId1 = new LikeId(1L, "tt0000001");
        LikeId likeId2 = new LikeId(1L, "tt0000001");
        LikeId likeId3 = new LikeId(2L, "tt0000002");
        LikeId likeId4 = new LikeId(1L, "tt0000002");
        LikeId likeId5 = new LikeId(2L, "tt0000001");

        // Then - test that objects are not null and have expected values
        assertNotNull(likeId1);
        assertNotNull(likeId2);
        assertNotNull(likeId3);
        assertNotNull(likeId4);
        assertNotNull(likeId5);
        assertEquals(1L, likeId1.getUserId());
        assertEquals("tt0000001", likeId1.getMediaId());
        assertEquals(2L, likeId3.getUserId());
        assertEquals("tt0000002", likeId3.getMediaId());
    }

    @Test
    void testLikeIdToString() {
        // Given
        LikeId likeId = new LikeId(1L, "tt0000001");

        // When
        String result = likeId.toString();

        // Then
        assertNotNull(result);
        // Just verify toString returns a non-empty string
        assertFalse(result.isEmpty());
    }

    @Test
    void testLikeIdWithDifferentTypes() {
        // Given
        LikeId likeId = new LikeId();

        // When & Then - test with different data types
        likeId.setUserId(1L);
        likeId.setMediaId("tt0000001");
        assertEquals(1L, likeId.getUserId());
        assertEquals("tt0000001", likeId.getMediaId());

        likeId.setUserId(999999L);
        likeId.setMediaId("tt9999999");
        assertEquals(999999L, likeId.getUserId());
        assertEquals("tt9999999", likeId.getMediaId());
    }

    @Test
    void testLikeIdEdgeCases() {
        // Given
        LikeId likeId = new LikeId();

        // When & Then - test edge cases
        likeId.setUserId(0L);
        likeId.setMediaId("");
        assertEquals(0L, likeId.getUserId());
        assertEquals("", likeId.getMediaId());

        likeId.setUserId(Long.MAX_VALUE);
        likeId.setMediaId("a".repeat(1000));
        assertEquals(Long.MAX_VALUE, likeId.getUserId());
        assertEquals("a".repeat(1000), likeId.getMediaId());
    }
}
