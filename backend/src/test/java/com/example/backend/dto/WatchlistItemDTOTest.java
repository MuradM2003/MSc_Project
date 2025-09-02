package com.example.backend.dto;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class WatchlistItemDTOTest {

    @Test
    void testWatchlistItemDTOWithValidData() {
        // Given
        String mediaId = "tt0000001";
        Integer position = 1;

        // When
        WatchlistItemDTO dto = new WatchlistItemDTO(mediaId, position);

        // Then
        assertNotNull(dto);
        assertEquals(mediaId, dto.mediaId());
        assertEquals(position, dto.position());
    }

    @Test
    void testWatchlistItemDTOWithNullValues() {
        // When
        WatchlistItemDTO dto = new WatchlistItemDTO(null, null);

        // Then
        assertNotNull(dto);
        assertNull(dto.mediaId());
        assertNull(dto.position());
    }

    @Test
    void testWatchlistItemDTOWithNullMediaId() {
        // Given
        Integer position = 1;

        // When
        WatchlistItemDTO dto = new WatchlistItemDTO(null, position);

        // Then
        assertNotNull(dto);
        assertNull(dto.mediaId());
        assertEquals(position, dto.position());
    }

    @Test
    void testWatchlistItemDTOWithNullPosition() {
        // Given
        String mediaId = "tt0000001";

        // When
        WatchlistItemDTO dto = new WatchlistItemDTO(mediaId, null);

        // Then
        assertNotNull(dto);
        assertEquals(mediaId, dto.mediaId());
        assertNull(dto.position());
    }

    @Test
    void testWatchlistItemDTOWithDifferentPositions() {
        // Given
        String mediaId = "tt0000001";

        // When
        WatchlistItemDTO dto1 = new WatchlistItemDTO(mediaId, 1);
        WatchlistItemDTO dto2 = new WatchlistItemDTO(mediaId, 100);
        WatchlistItemDTO dto3 = new WatchlistItemDTO(mediaId, 0);
        WatchlistItemDTO dto4 = new WatchlistItemDTO(mediaId, -1);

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
    void testWatchlistItemDTOWithDifferentMediaIds() {
        // Given
        Integer position = 1;

        // When
        WatchlistItemDTO dto1 = new WatchlistItemDTO("tt0000001", position);
        WatchlistItemDTO dto2 = new WatchlistItemDTO("tt9999999", position);
        WatchlistItemDTO dto3 = new WatchlistItemDTO("", position);
        WatchlistItemDTO dto4 = new WatchlistItemDTO("a".repeat(1000), position);

        // Then
        assertNotNull(dto1);
        assertNotNull(dto2);
        assertNotNull(dto3);
        assertNotNull(dto4);
        assertEquals("tt0000001", dto1.mediaId());
        assertEquals("tt9999999", dto2.mediaId());
        assertEquals("", dto3.mediaId());
        assertEquals("a".repeat(1000), dto4.mediaId());
    }

    @Test
    void testWatchlistItemDTOEqualsAndHashCode() {
        // Given
        WatchlistItemDTO dto1 = new WatchlistItemDTO("tt0000001", 1);
        WatchlistItemDTO dto2 = new WatchlistItemDTO("tt0000001", 1);
        WatchlistItemDTO dto3 = new WatchlistItemDTO("tt0000002", 1);
        WatchlistItemDTO dto4 = new WatchlistItemDTO("tt0000001", 2);

        // Then
        assertEquals(dto1, dto2);
        assertNotEquals(dto1, dto3);
        assertNotEquals(dto1, dto4);
        
        assertEquals(dto1.hashCode(), dto2.hashCode());
        assertNotEquals(dto1.hashCode(), dto3.hashCode());
    }

    @Test
    void testWatchlistItemDTOToString() {
        // Given
        WatchlistItemDTO dto = new WatchlistItemDTO("tt0000001", 1);

        // When
        String result = dto.toString();

        // Then
        assertNotNull(result);
        assertTrue(result.contains("tt0000001"));
        assertTrue(result.contains("1"));
    }

    @Test
    void testWatchlistItemDTOImmutability() {
        // Given
        String originalMediaId = "tt0000001";
        Integer originalPosition = 1;
        WatchlistItemDTO dto = new WatchlistItemDTO(originalMediaId, originalPosition);

        // When - try to modify the original objects
        // Note: Since this is a record, it's immutable by design
        // This test verifies that the DTO maintains its values

        // Then
        assertEquals(originalMediaId, dto.mediaId());
        assertEquals(originalPosition, dto.position());
    }

    @Test
    void testWatchlistItemDTOWithBoundaryValues() {
        // Given
        String mediaId = "tt0000001";

        // When
        WatchlistItemDTO dto1 = new WatchlistItemDTO(mediaId, Integer.MIN_VALUE);
        WatchlistItemDTO dto2 = new WatchlistItemDTO(mediaId, Integer.MAX_VALUE);

        // Then
        assertNotNull(dto1);
        assertNotNull(dto2);
        assertEquals(Integer.MIN_VALUE, dto1.position());
        assertEquals(Integer.MAX_VALUE, dto2.position());
    }

    @Test
    void testWatchlistItemDTOWithSpecialCharacters() {
        // Given
        String specialMediaId = "tt0000001_with_special_chars: @#$%^&*()";
        Integer position = 1;

        // When
        WatchlistItemDTO dto = new WatchlistItemDTO(specialMediaId, position);

        // Then
        assertNotNull(dto);
        assertEquals(specialMediaId, dto.mediaId());
        assertEquals(position, dto.position());
    }
}
