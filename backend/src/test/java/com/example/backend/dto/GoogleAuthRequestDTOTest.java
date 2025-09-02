package com.example.backend.dto;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GoogleAuthRequestDTOTest {

    @Test
    void testGoogleAuthRequestDTOWithValidToken() {
        // Given
        String idToken = "eyJhbGciOiJSUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJhY2NvdW50cy5nb29nbGUuY29tIiwiYXVkIjoiMTIzNDU2Nzg5MC5hcHBzLmdvb2dsZXVzZXJjb250ZW50LmNvbSIsInN1YiI6IjEyMzQ1Njc4OTAiLCJlbWFpbCI6InRlc3RAZ29vZ2xlLmNvbSIsIm5hbWUiOiJUZXN0IFVzZXIiLCJwaWN0dXJlIjoiaHR0cDovL2V4YW1wbGUuY29tL3BpYy5qcGciLCJhdF9oYXNoIjoiMTIzNDU2Nzg5MCIsImlhdCI6MTYzNDU2Nzg5MCwiZXhwIjoxNjM0NTcxNDkwfQ.signature";

        // When
        GoogleAuthRequestDTO dto = new GoogleAuthRequestDTO(idToken);

        // Then
        assertNotNull(dto);
        assertEquals(idToken, dto.idToken());
    }

    @Test
    void testGoogleAuthRequestDTOWithNullToken() {
        // When
        GoogleAuthRequestDTO dto = new GoogleAuthRequestDTO(null);

        // Then
        assertNotNull(dto);
        assertNull(dto.idToken());
    }

    @Test
    void testGoogleAuthRequestDTOWithEmptyToken() {
        // When
        GoogleAuthRequestDTO dto = new GoogleAuthRequestDTO("");

        // Then
        assertNotNull(dto);
        assertEquals("", dto.idToken());
        assertTrue(dto.idToken().isEmpty());
    }

    @Test
    void testGoogleAuthRequestDTOWithShortToken() {
        // When
        GoogleAuthRequestDTO dto = new GoogleAuthRequestDTO("short");

        // Then
        assertNotNull(dto);
        assertEquals("short", dto.idToken());
    }

    @Test
    void testGoogleAuthRequestDTOWithSpecialCharacters() {
        // Given
        String idToken = "token_with_special_chars: @#$%^&*()_+-=[]{}|;':\",./<>?";

        // When
        GoogleAuthRequestDTO dto = new GoogleAuthRequestDTO(idToken);

        // Then
        assertNotNull(dto);
        assertEquals(idToken, dto.idToken());
    }

    @Test
    void testGoogleAuthRequestDTOWithUnicodeCharacters() {
        // Given
        String idToken = "token_with_unicode: 🚀🌟🎉";

        // When
        GoogleAuthRequestDTO dto = new GoogleAuthRequestDTO(idToken);

        // Then
        assertNotNull(dto);
        assertEquals(idToken, dto.idToken());
    }

    @Test
    void testGoogleAuthRequestDTOEqualsAndHashCode() {
        // Given
        String idToken1 = "token123";
        String idToken2 = "token123";
        String idToken3 = "different_token";

        GoogleAuthRequestDTO dto1 = new GoogleAuthRequestDTO(idToken1);
        GoogleAuthRequestDTO dto2 = new GoogleAuthRequestDTO(idToken2);
        GoogleAuthRequestDTO dto3 = new GoogleAuthRequestDTO(idToken3);

        // Then
        assertEquals(dto1, dto2);
        assertNotEquals(dto1, dto3);
        assertEquals(dto1.hashCode(), dto2.hashCode());
        assertNotEquals(dto1.hashCode(), dto3.hashCode());
    }

    @Test
    void testGoogleAuthRequestDTOToString() {
        // Given
        String idToken = "test_token_123";

        GoogleAuthRequestDTO dto = new GoogleAuthRequestDTO(idToken);

        // When
        String result = dto.toString();

        // Then
        assertNotNull(result);
        assertTrue(result.contains("test_token_123"));
    }

    @Test
    void testGoogleAuthRequestDTOImmutability() {
        // Given
        String originalToken = "original_token";
        GoogleAuthRequestDTO dto = new GoogleAuthRequestDTO(originalToken);

        // When - try to modify the original string
        // Note: Since this is a record, it's immutable by design
        // This test verifies that the DTO maintains its value

        // Then
        assertEquals(originalToken, dto.idToken());
    }

    @Test
    void testGoogleAuthRequestDTOWithVeryLongToken() {
        // Given
        String longToken = "a".repeat(10000); // 10k character token

        // When
        GoogleAuthRequestDTO dto = new GoogleAuthRequestDTO(longToken);

        // Then
        assertNotNull(dto);
        assertEquals(longToken, dto.idToken());
        assertEquals(10000, dto.idToken().length());
    }
}
