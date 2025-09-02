package com.example.backend.dto;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MeResponseDTOTest {

    @Test
    void testMeResponseDTOWithValidData() {
        // Given
        Long id = 1L;
        String email = "test@example.com";
        String username = "testuser";

        // When
        MeResponseDTO dto = new MeResponseDTO(id, email, username);

        // Then
        assertNotNull(dto);
        assertEquals(id, dto.id());
        assertEquals(email, dto.email());
        assertEquals(username, dto.username());
    }

    @Test
    void testMeResponseDTOWithNullValues() {
        // When
        MeResponseDTO dto = new MeResponseDTO(null, null, null);

        // Then
        assertNotNull(dto);
        assertNull(dto.id());
        assertNull(dto.email());
        assertNull(dto.username());
    }

    @Test
    void testMeResponseDTOWithNullId() {
        // Given
        String email = "test@example.com";
        String username = "testuser";

        // When
        MeResponseDTO dto = new MeResponseDTO(null, email, username);

        // Then
        assertNotNull(dto);
        assertNull(dto.id());
        assertEquals(email, dto.email());
        assertEquals(username, dto.username());
    }

    @Test
    void testMeResponseDTOWithNullEmail() {
        // Given
        Long id = 1L;
        String username = "testuser";

        // When
        MeResponseDTO dto = new MeResponseDTO(id, null, username);

        // Then
        assertNotNull(dto);
        assertEquals(id, dto.id());
        assertNull(dto.email());
        assertEquals(username, dto.username());
    }

    @Test
    void testMeResponseDTOWithNullUsername() {
        // Given
        Long id = 1L;
        String email = "test@example.com";

        // When
        MeResponseDTO dto = new MeResponseDTO(id, email, null);

        // Then
        assertNotNull(dto);
        assertEquals(id, dto.id());
        assertEquals(email, dto.email());
        assertNull(dto.username());
    }

    @Test
    void testMeResponseDTOWithDifferentIds() {
        // Given
        String email = "test@example.com";
        String username = "testuser";

        // When
        MeResponseDTO dto1 = new MeResponseDTO(1L, email, username);
        MeResponseDTO dto2 = new MeResponseDTO(999999L, email, username);
        MeResponseDTO dto3 = new MeResponseDTO(0L, email, username);
        MeResponseDTO dto4 = new MeResponseDTO(Long.MAX_VALUE, email, username);

        // Then
        assertNotNull(dto1);
        assertNotNull(dto2);
        assertNotNull(dto3);
        assertNotNull(dto4);
        assertEquals(1L, dto1.id());
        assertEquals(999999L, dto2.id());
        assertEquals(0L, dto3.id());
        assertEquals(Long.MAX_VALUE, dto4.id());
    }

    @Test
    void testMeResponseDTOWithDifferentEmails() {
        // Given
        Long id = 1L;
        String username = "testuser";

        // When
        MeResponseDTO dto1 = new MeResponseDTO(id, "test@example.com", username);
        MeResponseDTO dto2 = new MeResponseDTO(id, "another@test.com", username);
        MeResponseDTO dto3 = new MeResponseDTO(id, "", username);
        MeResponseDTO dto4 = new MeResponseDTO(id, "very.long.email.address@very.long.domain.com", username);

        // Then
        assertNotNull(dto1);
        assertNotNull(dto2);
        assertNotNull(dto3);
        assertNotNull(dto4);
        assertEquals("test@example.com", dto1.email());
        assertEquals("another@test.com", dto2.email());
        assertEquals("", dto3.email());
        assertEquals("very.long.email.address@very.long.domain.com", dto4.email());
    }

    @Test
    void testMeResponseDTOWithDifferentUsernames() {
        // Given
        Long id = 1L;
        String email = "test@example.com";

        // When
        MeResponseDTO dto1 = new MeResponseDTO(id, email, "testuser");
        MeResponseDTO dto2 = new MeResponseDTO(id, email, "anotheruser");
        MeResponseDTO dto3 = new MeResponseDTO(id, email, "");
        MeResponseDTO dto4 = new MeResponseDTO(id, email, "very_long_username_with_many_characters");

        // Then
        assertNotNull(dto1);
        assertNotNull(dto2);
        assertNotNull(dto3);
        assertNotNull(dto4);
        assertEquals("testuser", dto1.username());
        assertEquals("anotheruser", dto2.username());
        assertEquals("", dto3.username());
        assertEquals("very_long_username_with_many_characters", dto4.username());
    }

    @Test
    void testMeResponseDTOEqualsAndHashCode() {
        // Given
        MeResponseDTO dto1 = new MeResponseDTO(1L, "test@example.com", "testuser");
        MeResponseDTO dto2 = new MeResponseDTO(1L, "test@example.com", "testuser");
        MeResponseDTO dto3 = new MeResponseDTO(2L, "test@example.com", "testuser");
        MeResponseDTO dto4 = new MeResponseDTO(1L, "different@example.com", "testuser");
        MeResponseDTO dto5 = new MeResponseDTO(1L, "test@example.com", "differentuser");

        // Then
        assertEquals(dto1, dto2);
        assertNotEquals(dto1, dto3);
        assertNotEquals(dto1, dto4);
        assertNotEquals(dto1, dto5);
        
        assertEquals(dto1.hashCode(), dto2.hashCode());
        assertNotEquals(dto1.hashCode(), dto3.hashCode());
    }

    @Test
    void testMeResponseDTOToString() {
        // Given
        MeResponseDTO dto = new MeResponseDTO(1L, "test@example.com", "testuser");

        // When
        String result = dto.toString();

        // Then
        assertNotNull(result);
        assertTrue(result.contains("1"));
        assertTrue(result.contains("test@example.com"));
        assertTrue(result.contains("testuser"));
    }

    @Test
    void testMeResponseDTOImmutability() {
        // Given
        Long originalId = 1L;
        String originalEmail = "test@example.com";
        String originalUsername = "testuser";
        MeResponseDTO dto = new MeResponseDTO(originalId, originalEmail, originalUsername);

        // When - try to modify the original objects
        // Note: Since this is a record, it's immutable by design
        // This test verifies that the DTO maintains its values

        // Then
        assertEquals(originalId, dto.id());
        assertEquals(originalEmail, dto.email());
        assertEquals(originalUsername, dto.username());
    }

    @Test
    void testMeResponseDTOWithSpecialCharacters() {
        // Given
        Long id = 1L;
        String email = "test+special@example.com";
        String username = "test_user_with_special_chars: @#$%^&*()";

        // When
        MeResponseDTO dto = new MeResponseDTO(id, email, username);

        // Then
        assertNotNull(dto);
        assertEquals(id, dto.id());
        assertEquals(email, dto.email());
        assertEquals(username, dto.username());
    }

    @Test
    void testMeResponseDTOWithUnicodeCharacters() {
        // Given
        Long id = 1L;
        String email = "test@example.com";
        String username = "testuser_with_unicode: 🚀🌟🎉";

        // When
        MeResponseDTO dto = new MeResponseDTO(id, email, username);

        // Then
        assertNotNull(dto);
        assertEquals(id, dto.id());
        assertEquals(email, dto.email());
        assertEquals(username, dto.username());
    }
}
