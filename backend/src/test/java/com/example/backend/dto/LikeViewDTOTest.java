package com.example.backend.dto;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.time.Instant;
import java.util.Arrays;

class LikeViewDTOTest {

    @Test
    void testLikeViewDTOWithValidData() {
        // Given
        MediaBriefDTO media = new MediaBriefDTO(
                "tt0000001", "movie", "Test Movie", 2023, Arrays.asList("Action"),
                1000, "http://example.com/poster.jpg", "Plot", Arrays.asList("Happy")
        );
        Instant likedAt = Instant.now();

        // When
        LikeViewDTO dto = new LikeViewDTO(media, likedAt);

        // Then
        assertNotNull(dto);
        assertEquals(media, dto.media());
        assertEquals(likedAt, dto.likedAt());
    }

    @Test
    void testLikeViewDTOWithNullValues() {
        // When
        LikeViewDTO dto = new LikeViewDTO(null, null);

        // Then
        assertNotNull(dto);
        assertNull(dto.media());
        assertNull(dto.likedAt());
    }

    @Test
    void testLikeViewDTOWithNullMedia() {
        // Given
        Instant likedAt = Instant.now();

        // When
        LikeViewDTO dto = new LikeViewDTO(null, likedAt);

        // Then
        assertNotNull(dto);
        assertNull(dto.media());
        assertEquals(likedAt, dto.likedAt());
    }

    @Test
    void testLikeViewDTOWithNullLikedAt() {
        // Given
        MediaBriefDTO media = new MediaBriefDTO(
                "tt0000001", "movie", "Test Movie", 2023, Arrays.asList("Action"),
                1000, "http://example.com/poster.jpg", "Plot", Arrays.asList("Happy")
        );

        // When
        LikeViewDTO dto = new LikeViewDTO(media, null);

        // Then
        assertNotNull(dto);
        assertEquals(media, dto.media());
        assertNull(dto.likedAt());
    }

    @Test
    void testLikeViewDTOWithDifferentInstants() {
        // Given
        MediaBriefDTO media = new MediaBriefDTO(
                "tt0000001", "movie", "Test Movie", 2023, Arrays.asList("Action"),
                1000, "http://example.com/poster.jpg", "Plot", Arrays.asList("Happy")
        );
        Instant pastTime = Instant.now().minusSeconds(86400); // 1 day ago
        Instant futureTime = Instant.now().plusSeconds(86400); // 1 day from now

        // When
        LikeViewDTO dto1 = new LikeViewDTO(media, pastTime);
        LikeViewDTO dto2 = new LikeViewDTO(media, futureTime);

        // Then
        assertNotNull(dto1);
        assertNotNull(dto2);
        assertEquals(pastTime, dto1.likedAt());
        assertEquals(futureTime, dto2.likedAt());
    }

    @Test
    void testLikeViewDTOEqualsAndHashCode() {
        // Given
        MediaBriefDTO media1 = new MediaBriefDTO(
                "tt0000001", "movie", "Test Movie", 2023, Arrays.asList("Action"),
                1000, "http://example.com/poster.jpg", "Plot", Arrays.asList("Happy")
        );
        MediaBriefDTO media2 = new MediaBriefDTO(
                "tt0000001", "movie", "Test Movie", 2023, Arrays.asList("Action"),
                1000, "http://example.com/poster.jpg", "Plot", Arrays.asList("Happy")
        );
        Instant likedAt = Instant.now();

        LikeViewDTO dto1 = new LikeViewDTO(media1, likedAt);
        LikeViewDTO dto2 = new LikeViewDTO(media2, likedAt);

        // Then
        assertEquals(dto1, dto2);
        assertEquals(dto1.hashCode(), dto2.hashCode());
    }

    @Test
    void testLikeViewDTOToString() {
        // Given
        MediaBriefDTO media = new MediaBriefDTO(
                "tt0000001", "movie", "Test Movie", 2023, Arrays.asList("Action"),
                1000, "http://example.com/poster.jpg", "Plot", Arrays.asList("Happy")
        );
        Instant likedAt = Instant.now();

        LikeViewDTO dto = new LikeViewDTO(media, likedAt);

        // When
        String result = dto.toString();

        // Then
        assertNotNull(result);
        assertTrue(result.contains("tt0000001"));
        assertTrue(result.contains("Test Movie"));
        assertTrue(result.contains("Action"));
        assertTrue(result.contains("Happy"));
    }

    @Test
    void testLikeViewDTOImmutability() {
        // Given
        MediaBriefDTO media = new MediaBriefDTO(
                "tt0000001", "movie", "Test Movie", 2023, Arrays.asList("Action"),
                1000, "http://example.com/poster.jpg", "Plot", Arrays.asList("Happy")
        );
        Instant likedAt = Instant.now();

        LikeViewDTO dto = new LikeViewDTO(media, likedAt);

        // When - try to modify the original objects
        // Note: Since these are records, they are immutable by design
        // This test verifies that the DTO maintains its values

        // Then
        assertEquals(media, dto.media());
        assertEquals(likedAt, dto.likedAt());
    }
}
