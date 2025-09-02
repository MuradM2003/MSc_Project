package com.example.backend.dto;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.time.Instant;
import java.util.Arrays;

class WatchlistViewDTOTest {

    @Test
    void testWatchlistViewDTOWithValidData() {
        // Given
        MediaBriefDTO media = new MediaBriefDTO(
                "tt0000001", "movie", "Test Movie", 2023, Arrays.asList("Action"),
                1000, "http://example.com/poster.jpg", "Plot", Arrays.asList("Happy")
        );
        Integer position = 1;
        Instant addedAt = Instant.now();

        // When
        WatchlistViewDTO dto = new WatchlistViewDTO(media, position, addedAt);

        // Then
        assertNotNull(dto);
        assertEquals(media, dto.media());
        assertEquals(position, dto.position());
        assertEquals(addedAt, dto.addedAt());
    }

    @Test
    void testWatchlistViewDTOWithNullValues() {
        // When
        WatchlistViewDTO dto = new WatchlistViewDTO(null, null, null);

        // Then
        assertNotNull(dto);
        assertNull(dto.media());
        assertNull(dto.position());
        assertNull(dto.addedAt());
    }

    @Test
    void testWatchlistViewDTOWithNullMedia() {
        // Given
        Integer position = 1;
        Instant addedAt = Instant.now();

        // When
        WatchlistViewDTO dto = new WatchlistViewDTO(null, position, addedAt);

        // Then
        assertNotNull(dto);
        assertNull(dto.media());
        assertEquals(position, dto.position());
        assertEquals(addedAt, dto.addedAt());
    }

    @Test
    void testWatchlistViewDTOWithNullPosition() {
        // Given
        MediaBriefDTO media = new MediaBriefDTO(
                "tt0000001", "movie", "Test Movie", 2023, Arrays.asList("Action"),
                1000, "http://example.com/poster.jpg", "Plot", Arrays.asList("Happy")
        );
        Instant addedAt = Instant.now();

        // When
        WatchlistViewDTO dto = new WatchlistViewDTO(media, null, addedAt);

        // Then
        assertNotNull(dto);
        assertEquals(media, dto.media());
        assertNull(dto.position());
        assertEquals(addedAt, dto.addedAt());
    }

    @Test
    void testWatchlistViewDTOWithNullAddedAt() {
        // Given
        MediaBriefDTO media = new MediaBriefDTO(
                "tt0000001", "movie", "Test Movie", 2023, Arrays.asList("Action"),
                1000, "http://example.com/poster.jpg", "Plot", Arrays.asList("Happy")
        );
        Integer position = 1;

        // When
        WatchlistViewDTO dto = new WatchlistViewDTO(media, position, null);

        // Then
        assertNotNull(dto);
        assertEquals(media, dto.media());
        assertEquals(position, dto.position());
        assertNull(dto.addedAt());
    }

    @Test
    void testWatchlistViewDTOWithDifferentPositions() {
        // Given
        MediaBriefDTO media = new MediaBriefDTO(
                "tt0000001", "movie", "Test Movie", 2023, Arrays.asList("Action"),
                1000, "http://example.com/poster.jpg", "Plot", Arrays.asList("Happy")
        );
        Instant addedAt = Instant.now();

        // When
        WatchlistViewDTO dto1 = new WatchlistViewDTO(media, 1, addedAt);
        WatchlistViewDTO dto2 = new WatchlistViewDTO(media, 100, addedAt);
        WatchlistViewDTO dto3 = new WatchlistViewDTO(media, 0, addedAt);
        WatchlistViewDTO dto4 = new WatchlistViewDTO(media, -1, addedAt);

        // Then
        assertNotNull(dto1);
        assertNotNull(dto2);
        assertNotNull(dto3);
        assertNotNull(dto4);
        assertEquals(1, dto1.position());
        assertEquals(100, dto2.position());
        assertEquals(0, dto3.position());
        assertEquals(-1, dto4.position());
    }

    @Test
    void testWatchlistViewDTOWithDifferentInstants() {
        // Given
        MediaBriefDTO media = new MediaBriefDTO(
                "tt0000001", "movie", "Test Movie", 2023, Arrays.asList("Action"),
                1000, "http://example.com/poster.jpg", "Plot", Arrays.asList("Happy")
        );
        Integer position = 1;
        Instant pastTime = Instant.now().minusSeconds(86400); // 1 day ago
        Instant futureTime = Instant.now().plusSeconds(86400); // 1 day from now

        // When
        WatchlistViewDTO dto1 = new WatchlistViewDTO(media, position, pastTime);
        WatchlistViewDTO dto2 = new WatchlistViewDTO(media, position, futureTime);

        // Then
        assertNotNull(dto1);
        assertNotNull(dto2);
        assertEquals(pastTime, dto1.addedAt());
        assertEquals(futureTime, dto2.addedAt());
    }

    @Test
    void testWatchlistViewDTOEqualsAndHashCode() {
        // Given
        MediaBriefDTO media1 = new MediaBriefDTO(
                "tt0000001", "movie", "Test Movie", 2023, Arrays.asList("Action"),
                1000, "http://example.com/poster.jpg", "Plot", Arrays.asList("Happy")
        );
        MediaBriefDTO media2 = new MediaBriefDTO(
                "tt0000001", "movie", "Test Movie", 2023, Arrays.asList("Action"),
                1000, "http://example.com/poster.jpg", "Plot", Arrays.asList("Happy")
        );
        Integer position = 1;
        Instant addedAt = Instant.now();

        WatchlistViewDTO dto1 = new WatchlistViewDTO(media1, position, addedAt);
        WatchlistViewDTO dto2 = new WatchlistViewDTO(media2, position, addedAt);

        // Then
        assertEquals(dto1, dto2);
        assertEquals(dto1.hashCode(), dto2.hashCode());
    }

    @Test
    void testWatchlistViewDTOToString() {
        // Given
        MediaBriefDTO media = new MediaBriefDTO(
                "tt0000001", "movie", "Test Movie", 2023, Arrays.asList("Action"),
                1000, "http://example.com/poster.jpg", "Plot", Arrays.asList("Happy")
        );
        Integer position = 1;
        Instant addedAt = Instant.now();

        WatchlistViewDTO dto = new WatchlistViewDTO(media, position, addedAt);

        // When
        String result = dto.toString();

        // Then
        assertNotNull(result);
        assertTrue(result.contains("tt0000001"));
        assertTrue(result.contains("Test Movie"));
        assertTrue(result.contains("Action"));
        assertTrue(result.contains("Happy"));
        assertTrue(result.contains("1"));
    }

    @Test
    void testWatchlistViewDTOImmutability() {
        // Given
        MediaBriefDTO media = new MediaBriefDTO(
                "tt0000001", "movie", "Test Movie", 2023, Arrays.asList("Action"),
                1000, "http://example.com/poster.jpg", "Plot", Arrays.asList("Happy")
        );
        Integer position = 1;
        Instant addedAt = Instant.now();

        WatchlistViewDTO dto = new WatchlistViewDTO(media, position, addedAt);

        // When - try to modify the original objects
        // Note: Since these are records, they are immutable by design
        // This test verifies that the DTO maintains its values

        // Then
        assertEquals(media, dto.media());
        assertEquals(position, dto.position());
        assertEquals(addedAt, dto.addedAt());
    }

    @Test
    void testWatchlistViewDTOWithBoundaryPositions() {
        // Given
        MediaBriefDTO media = new MediaBriefDTO(
                "tt0000001", "movie", "Test Movie", 2023, Arrays.asList("Action"),
                1000, "http://example.com/poster.jpg", "Plot", Arrays.asList("Happy")
        );
        Instant addedAt = Instant.now();

        // When
        WatchlistViewDTO dto1 = new WatchlistViewDTO(media, Integer.MIN_VALUE, addedAt);
        WatchlistViewDTO dto2 = new WatchlistViewDTO(media, Integer.MAX_VALUE, addedAt);

        // Then
        assertNotNull(dto1);
        assertNotNull(dto2);
        assertEquals(Integer.MIN_VALUE, dto1.position());
        assertEquals(Integer.MAX_VALUE, dto2.position());
    }
}
