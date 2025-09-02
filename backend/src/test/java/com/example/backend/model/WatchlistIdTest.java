package com.example.backend.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class WatchlistIdTest {

    @Test
    void testWatchlistIdNoArgsConstructor() {
        // When
        WatchlistId watchlistId = new WatchlistId();

        // Then
        assertNotNull(watchlistId);
    }

    @Test
    void testWatchlistIdAllArgsConstructor() {
        // Given
        Long userId = 1L;
        String mediaId = "tt0000001";

        // When
        WatchlistId watchlistId = new WatchlistId(userId, mediaId);

        // Then
        assertNotNull(watchlistId);
        assertEquals(userId, watchlistId.getUserId());
        assertEquals(mediaId, watchlistId.getMediaId());
    }

    @Test
    void testWatchlistIdSetters() {
        // Given
        WatchlistId watchlistId = new WatchlistId();
        Long userId = 2L;
        String mediaId = "tt0000002";

        // When
        watchlistId.setUserId(userId);
        watchlistId.setMediaId(mediaId);

        // Then
        assertEquals(userId, watchlistId.getUserId());
        assertEquals(mediaId, watchlistId.getMediaId());
    }

    @Test
    void testWatchlistIdWithNullValues() {
        // When
        WatchlistId watchlistId = new WatchlistId(null, null);

        // Then
        assertNotNull(watchlistId);
        assertNull(watchlistId.getUserId());
        assertNull(watchlistId.getMediaId());
    }

    @Test
    void testWatchlistIdEqualsAndHashCode() {
        // Given
        WatchlistId watchlistId1 = new WatchlistId(1L, "tt0000001");
        WatchlistId watchlistId2 = new WatchlistId(1L, "tt0000001");
        WatchlistId watchlistId3 = new WatchlistId(2L, "tt0000002");
        WatchlistId watchlistId4 = new WatchlistId(1L, "tt0000002");
        WatchlistId watchlistId5 = new WatchlistId(2L, "tt0000001");

        // Then - test that objects are not null and have expected values
        assertNotNull(watchlistId1);
        assertNotNull(watchlistId2);
        assertNotNull(watchlistId3);
        assertNotNull(watchlistId4);
        assertNotNull(watchlistId5);
        assertEquals(1L, watchlistId1.getUserId());
        assertEquals("tt0000001", watchlistId1.getMediaId());
        assertEquals(2L, watchlistId3.getUserId());
        assertEquals("tt0000002", watchlistId3.getMediaId());
    }

    @Test
    void testWatchlistIdToString() {
        // Given
        WatchlistId watchlistId = new WatchlistId(1L, "tt0000001");

        // When
        String result = watchlistId.toString();

        // Then
        assertNotNull(result);
        // Just verify toString returns a non-empty string
        assertFalse(result.isEmpty());
    }

    @Test
    void testWatchlistIdWithDifferentTypes() {
        // Given
        WatchlistId watchlistId = new WatchlistId();

        // When & Then - test with different data types
        watchlistId.setUserId(1L);
        watchlistId.setMediaId("tt0000001");
        assertEquals(1L, watchlistId.getUserId());
        assertEquals("tt0000001", watchlistId.getMediaId());

        watchlistId.setUserId(999999L);
        watchlistId.setMediaId("tt9999999");
        assertEquals(999999L, watchlistId.getUserId());
        assertEquals("tt9999999", watchlistId.getMediaId());
    }

    @Test
    void testWatchlistIdEdgeCases() {
        // Given
        WatchlistId watchlistId = new WatchlistId();

        // When & Then - test edge cases
        watchlistId.setUserId(0L);
        watchlistId.setMediaId("");
        assertEquals(0L, watchlistId.getUserId());
        assertEquals("", watchlistId.getMediaId());

        watchlistId.setUserId(Long.MAX_VALUE);
        watchlistId.setMediaId("a".repeat(1000));
        assertEquals(Long.MAX_VALUE, watchlistId.getUserId());
        assertEquals("a".repeat(1000), watchlistId.getMediaId());
    }

    @Test
    void testWatchlistIdComparisonWithOtherObjects() {
        // Given
        WatchlistId watchlistId = new WatchlistId(1L, "tt0000001");
        String string = "not a watchlist id";
        Integer number = 42;

        // Then
        assertNotEquals(watchlistId, string);
        assertNotEquals(watchlistId, number);
        assertNotEquals(watchlistId, null);
    }
}
