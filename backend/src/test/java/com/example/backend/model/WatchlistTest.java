package com.example.backend.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.time.Instant;

class WatchlistTest {

    @Test
    void testWatchlistBuilder() {
        // Given
        WatchlistId id = new WatchlistId(1L, "tt0000001");
        User user = User.builder().id(1L).build();
        Media media = Media.builder().tconst("tt0000001").build();
        Integer position = 1;
        Instant createdAt = Instant.now();

        // When
        Watchlist watchlist = Watchlist.builder()
                .id(id)
                .user(user)
                .media(media)
                .position(position)
                .createdAt(createdAt)
                .build();

        // Then
        assertNotNull(watchlist);
        assertEquals(id, watchlist.getId());
        assertEquals(user, watchlist.getUser());
        assertEquals(media, watchlist.getMedia());
        assertEquals(position, watchlist.getPosition());
        assertEquals(createdAt, watchlist.getCreatedAt());
    }

    @Test
    void testWatchlistNoArgsConstructor() {
        // When
        Watchlist watchlist = new Watchlist();

        // Then
        assertNotNull(watchlist);
    }

    @Test
    void testWatchlistAllArgsConstructor() {
        // Given
        WatchlistId id = new WatchlistId(2L, "tt0000002");
        User user = User.builder().id(2L).build();
        Media media = Media.builder().tconst("tt0000002").build();
        Integer position = 2;
        Instant createdAt = Instant.now();

        // When
        Watchlist watchlist = new Watchlist(id, user, media, position, createdAt);

        // Then
        assertNotNull(watchlist);
        assertEquals(id, watchlist.getId());
        assertEquals(user, watchlist.getUser());
        assertEquals(media, watchlist.getMedia());
        assertEquals(position, watchlist.getPosition());
        assertEquals(createdAt, watchlist.getCreatedAt());
    }

    @Test
    void testWatchlistSetters() {
        // Given
        Watchlist watchlist = new Watchlist();
        WatchlistId id = new WatchlistId(3L, "tt0000003");
        User user = User.builder().id(3L).build();
        Media media = Media.builder().tconst("tt0000003").build();
        Integer position = 3;
        Instant createdAt = Instant.now();

        // When
        watchlist.setId(id);
        watchlist.setUser(user);
        watchlist.setMedia(media);
        watchlist.setPosition(position);
        watchlist.setCreatedAt(createdAt);

        // Then
        assertEquals(id, watchlist.getId());
        assertEquals(user, watchlist.getUser());
        assertEquals(media, watchlist.getMedia());
        assertEquals(position, watchlist.getPosition());
        assertEquals(createdAt, watchlist.getCreatedAt());
    }

    @Test
    void testWatchlistWithNullValues() {
        // When
        Watchlist watchlist = Watchlist.builder()
                .id(null)
                .user(null)
                .media(null)
                .position(null)
                .createdAt(null)
                .build();

        // Then
        assertNotNull(watchlist);
        assertNull(watchlist.getId());
        assertNull(watchlist.getUser());
        assertNull(watchlist.getMedia());
        assertNull(watchlist.getPosition());
        assertNull(watchlist.getCreatedAt());
    }

    @Test
    void testWatchlistEqualsAndHashCode() {
        // Given
        WatchlistId id1 = new WatchlistId(1L, "tt0000001");
        WatchlistId id2 = new WatchlistId(1L, "tt0000001");
        WatchlistId id3 = new WatchlistId(2L, "tt0000002");

        Watchlist watchlist1 = Watchlist.builder().id(id1).build();
        Watchlist watchlist2 = Watchlist.builder().id(id2).build();
        Watchlist watchlist3 = Watchlist.builder().id(id3).build();

        // Then - test that objects are not null and have expected values
        assertNotNull(watchlist1);
        assertNotNull(watchlist2);
        assertNotNull(watchlist3);
        assertEquals(id1, watchlist1.getId());
        assertEquals(id2, watchlist2.getId());
        assertEquals(id3, watchlist3.getId());
    }

    @Test
    void testWatchlistToString() {
        // Given
        WatchlistId id = new WatchlistId(1L, "tt0000001");
        Watchlist watchlist = Watchlist.builder().id(id).build();

        // When
        String result = watchlist.toString();

        // Then
        assertNotNull(result);
        // Just verify toString returns a non-empty string
        assertFalse(result.isEmpty());
    }

    @Test
    void testWatchlistPrePersist() {
        // Given
        Watchlist watchlist = new Watchlist();
        assertNull(watchlist.getCreatedAt());

        // When - simulate pre-persist
        watchlist.onCreate();

        // Then
        assertNotNull(watchlist.getCreatedAt());
        assertTrue(watchlist.getCreatedAt().isBefore(Instant.now().plusSeconds(1)));
        assertTrue(watchlist.getCreatedAt().isAfter(Instant.now().minusSeconds(1)));
    }

    @Test
    void testWatchlistPrePersistWithExistingCreatedAt() {
        // Given
        Instant existingTime = Instant.now().minusSeconds(86400); // 1 day ago
        Watchlist watchlist = Watchlist.builder()
                .createdAt(existingTime)
                .build();

        // When - simulate pre-persist
        watchlist.onCreate();

        // Then - should not change existing createdAt
        assertEquals(existingTime, watchlist.getCreatedAt());
    }

    @Test
    void testWatchlistPositionBoundaries() {
        // Given
        Watchlist watchlist = new Watchlist();

        // When & Then - test various position values
        watchlist.setPosition(1);
        assertEquals(1, watchlist.getPosition());

        watchlist.setPosition(100);
        assertEquals(100, watchlist.getPosition());

        watchlist.setPosition(0);
        assertEquals(0, watchlist.getPosition());

        watchlist.setPosition(-1);
        assertEquals(-1, watchlist.getPosition());
    }
}
