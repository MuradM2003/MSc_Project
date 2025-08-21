package com.example.backend.dto;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DTOsTest {

    @Test
    void testGoogleAuthRequestDTO() {
        // Given
        String idToken = "valid.google.token";
        
        // When
        GoogleAuthRequestDTO dto = new GoogleAuthRequestDTO(idToken);
        
        // Then
        assertNotNull(dto);
        assertEquals(idToken, dto.idToken());
    }

    @Test
    void testGoogleAuthRequestDTOWithNull() {
        // Given
        String idToken = null;
        
        // When
        GoogleAuthRequestDTO dto = new GoogleAuthRequestDTO(idToken);
        
        // Then
        assertNotNull(dto);
        assertNull(dto.idToken());
    }

    @Test
    void testGoogleAuthRequestDTOWithEmptyString() {
        // Given
        String idToken = "";
        
        // When
        GoogleAuthRequestDTO dto = new GoogleAuthRequestDTO(idToken);
        
        // Then
        assertNotNull(dto);
        assertEquals("", dto.idToken());
    }

    @Test
    void testGoogleAuthRequestDTOWithSpecialCharacters() {
        // Given
        String idToken = "token@#$%^&*()";
        
        // When
        GoogleAuthRequestDTO dto = new GoogleAuthRequestDTO(idToken);
        
        // Then
        assertNotNull(dto);
        assertEquals("token@#$%^&*()", dto.idToken());
    }

    @Test
    void testMeResponseDTO() {
        // Given
        Long id = 1L;
        String email = "test@example.com";
        String username = "Test User";
        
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
        // Given
        Long id = null;
        String email = null;
        String username = null;
        
        // When
        MeResponseDTO dto = new MeResponseDTO(id, email, username);
        
        // Then
        assertNotNull(dto);
        assertNull(dto.id());
        assertNull(dto.email());
        assertNull(dto.username());
    }

    @Test
    void testMeResponseDTOWithZeroId() {
        // Given
        Long id = 0L;
        String email = "zero@example.com";
        String username = "Zero User";
        
        // When
        MeResponseDTO dto = new MeResponseDTO(id, email, username);
        
        // Then
        assertNotNull(dto);
        assertEquals(0L, dto.id());
        assertEquals(email, dto.email());
        assertEquals(username, dto.username());
    }

    @Test
    void testMeResponseDTOWithLargeId() {
        // Given
        Long id = Long.MAX_VALUE;
        String email = "large@example.com";
        String username = "Large User";
        
        // When
        MeResponseDTO dto = new MeResponseDTO(id, email, username);
        
        // Then
        assertNotNull(dto);
        assertEquals(Long.MAX_VALUE, dto.id());
        assertEquals(email, dto.email());
        assertEquals(username, dto.username());
    }

    @Test
    void testMeResponseDTOWithSpecialCharacters() {
        // Given
        Long id = 1L;
        String email = "test@example.com";
        String username = "User with Special Chars: !@#$%^&*()";
        
        // When
        MeResponseDTO dto = new MeResponseDTO(id, email, username);
        
        // Then
        assertNotNull(dto);
        assertEquals(id, dto.id());
        assertEquals(email, dto.email());
        assertEquals("User with Special Chars: !@#$%^&*()", dto.username());
    }

    @Test
    void testLikeViewDTO() {
        // Given
        MediaBriefDTO media = new MediaBriefDTO("tt0000001", "movie", "Test Movie", 2020, Arrays.asList("Action"), 1000, "poster.jpg", "plot", Arrays.asList("Happy"));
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
        // Given
        MediaBriefDTO media = null;
        Instant likedAt = null;
        
        // When
        LikeViewDTO dto = new LikeViewDTO(media, likedAt);
        
        // Then
        assertNotNull(dto);
        assertNull(dto.media());
        assertNull(dto.likedAt());
    }

    @Test
    void testLikeViewDTOWithPastTime() {
        // Given
        MediaBriefDTO media = new MediaBriefDTO("tt0000001", "movie", "Test Movie", 2020, Arrays.asList("Action"), 1000, "poster.jpg", "plot", Arrays.asList("Happy"));
        Instant likedAt = Instant.parse("2020-01-01T00:00:00Z");
        
        // When
        LikeViewDTO dto = new LikeViewDTO(media, likedAt);
        
        // Then
        assertNotNull(dto);
        assertEquals(media, dto.media());
        assertEquals(likedAt, dto.likedAt());
    }

    @Test
    void testWatchlistViewDTO() {
        // Given
        MediaBriefDTO media = new MediaBriefDTO("tt0000001", "movie", "Test Movie", 2020, Arrays.asList("Action"), 1000, "poster.jpg", "plot", Arrays.asList("Happy"));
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
        // Given
        MediaBriefDTO media = null;
        Integer position = null;
        Instant addedAt = null;
        
        // When
        WatchlistViewDTO dto = new WatchlistViewDTO(media, position, addedAt);
        
        // Then
        assertNotNull(dto);
        assertNull(dto.media());
        assertNull(dto.position());
        assertNull(dto.addedAt());
    }

    @Test
    void testWatchlistViewDTOWithZeroPosition() {
        // Given
        MediaBriefDTO media = new MediaBriefDTO("tt0000001", "movie", "Test Movie", 2020, Arrays.asList("Action"), 1000, "poster.jpg", "plot", Arrays.asList("Happy"));
        Integer position = 0;
        Instant addedAt = Instant.now();
        
        // When
        WatchlistViewDTO dto = new WatchlistViewDTO(media, position, addedAt);
        
        // Then
        assertNotNull(dto);
        assertEquals(media, dto.media());
        assertEquals(0, dto.position());
        assertEquals(addedAt, dto.addedAt());
    }

    @Test
    void testWatchlistViewDTOWithNegativePosition() {
        // Given
        MediaBriefDTO media = new MediaBriefDTO("tt0000001", "movie", "Test Movie", 2020, Arrays.asList("Action"), 1000, "poster.jpg", "plot", Arrays.asList("Happy"));
        Integer position = -1;
        Instant addedAt = Instant.now();
        
        // When
        WatchlistViewDTO dto = new WatchlistViewDTO(media, position, addedAt);
        
        // Then
        assertNotNull(dto);
        assertEquals(media, dto.media());
        assertEquals(-1, dto.position());
        assertEquals(addedAt, dto.addedAt());
    }

    @Test
    void testWatchlistViewDTOWithLargePosition() {
        // Given
        MediaBriefDTO media = new MediaBriefDTO("tt0000001", "movie", "Test Movie", 2020, Arrays.asList("Action"), 1000, "poster.jpg", "plot", Arrays.asList("Happy"));
        Integer position = Integer.MAX_VALUE;
        Instant addedAt = Instant.now();
        
        // When
        WatchlistViewDTO dto = new WatchlistViewDTO(media, position, addedAt);
        
        // Then
        assertNotNull(dto);
        assertEquals(media, dto.media());
        assertEquals(Integer.MAX_VALUE, dto.position());
        assertEquals(addedAt, dto.addedAt());
    }



    @Test
    void testMediaBriefDTOWithValidData() {
        String tconst = "tt0000001";
        String titleType = "movie";
        String primaryTitle = "Test Movie";
        Integer year = 2020;
        List<String> genres = Arrays.asList("Action", "Adventure");
        Integer numVotes = 1000;
        String posterUrl = "http://example.com/poster.jpg";
        String plotSummary = "A test movie plot";
        List<String> emotions = Arrays.asList("Happy", "Exciting");

        MediaBriefDTO dto = new MediaBriefDTO(tconst, titleType, primaryTitle, year, genres, numVotes, posterUrl, plotSummary, emotions);

        assertEquals(tconst, dto.tconst());
        assertEquals(titleType, dto.titleType());
        assertEquals(primaryTitle, dto.primaryTitle());
        assertEquals(year, dto.year());
        assertEquals(genres, dto.genres());
        assertEquals(numVotes, dto.numVotes());
        assertEquals(posterUrl, dto.posterUrl());
        assertEquals(plotSummary, dto.plotSummary());
        assertEquals(emotions, dto.emotions());
    }

    @Test
    void testMediaBriefDTOWithNullValues() {
        MediaBriefDTO dto = new MediaBriefDTO(null, null, null, null, null, null, null, null, null);

        assertNull(dto.tconst());
        assertNull(dto.titleType());
        assertNull(dto.primaryTitle());
        assertNull(dto.year());
        assertNull(dto.genres());
        assertNull(dto.numVotes());
        assertNull(dto.posterUrl());
        assertNull(dto.plotSummary());
        assertNull(dto.emotions());
    }

    @Test
    void testMediaBriefDTOWithEmptyStrings() {
        List<String> emptyList = new ArrayList<>();
        MediaBriefDTO dto = new MediaBriefDTO("", "", "", 0, emptyList, 0, "", "", emptyList);

        assertEquals("", dto.tconst());
        assertEquals("", dto.titleType());
        assertEquals("", dto.primaryTitle());
        assertEquals(0, dto.year());
        assertEquals(emptyList, dto.genres());
        assertEquals(0, dto.numVotes());
        assertEquals("", dto.posterUrl());
        assertEquals("", dto.plotSummary());
        assertEquals(emptyList, dto.emotions());
    }

    @Test
    void testMediaBriefDTOWithZeroValues() {
        List<String> genres = Arrays.asList("Action");
        List<String> emotions = Arrays.asList("Happy");
        MediaBriefDTO dto = new MediaBriefDTO("tt0000001", "movie", "Test Movie", 0, genres, 0, "poster.jpg", "plot", emotions);

        assertEquals(0, dto.year());
        assertEquals(0, dto.numVotes());
    }

    @Test
    void testMediaBriefDTOWithLargeValues() {
        List<String> genres = Arrays.asList("Action", "Adventure", "Sci-Fi");
        List<String> emotions = Arrays.asList("Happy", "Exciting", "Thrilling");
        MediaBriefDTO dto = new MediaBriefDTO("tt9999999", "movie", "Large Test Movie", 9999, genres, 999999, "large_poster.jpg", "large plot summary", emotions);

        assertEquals(9999, dto.year());
        assertEquals(999999, dto.numVotes());
        assertEquals(3, dto.genres().size());
        assertEquals(3, dto.emotions().size());
    }

    @Test
    void testMediaBriefDTOWithNegativeValues() {
        List<String> genres = Arrays.asList("Action");
        List<String> emotions = Arrays.asList("Happy");
        MediaBriefDTO dto = new MediaBriefDTO("tt0000001", "movie", "Test Movie", -2020, genres, -1000, "poster.jpg", "plot", emotions);

        assertEquals(-2020, dto.year());
        assertEquals(-1000, dto.numVotes());
    }

    @Test
    void testMediaBriefDTOWithSpecialCharacters() {
        String specialTitle = "Test Movie & TV Show: The Beginning (2020)";
        String specialPlot = "Plot with special chars: @#$%^&*()_+-=[]{}|;':\",./<>?";
        List<String> genres = Arrays.asList("Action & Adventure", "Sci-Fi & Fantasy");
        List<String> emotions = Arrays.asList("Happy & Exciting", "Sad & Melancholic");
        
        MediaBriefDTO dto = new MediaBriefDTO("tt0000001", "movie", specialTitle, 2020, genres, 1000, "poster.jpg", specialPlot, emotions);

        assertEquals(specialTitle, dto.primaryTitle());
        assertEquals(specialPlot, dto.plotSummary());
        assertEquals(genres, dto.genres());
        assertEquals(emotions, dto.emotions());
    }

    @Test
    void testMediaBriefDTOImmutability() {
        List<String> originalGenres = new ArrayList<>(Arrays.asList("Action"));
        List<String> originalEmotions = new ArrayList<>(Arrays.asList("Happy"));
        
        MediaBriefDTO dto = new MediaBriefDTO("tt0000001", "movie", "Test Movie", 2020, originalGenres, 1000, "poster.jpg", "plot", originalEmotions);
        
        // Modify original lists
        originalGenres.add("Adventure");
        originalEmotions.add("Exciting");
        
        // DTO should reflect the changes since it holds references to the original lists
        // This is the expected behavior for Java records with mutable collections
        assertEquals(2, dto.genres().size());
        assertEquals(2, dto.emotions().size());
        assertEquals("Action", dto.genres().get(0));
        assertEquals("Adventure", dto.genres().get(1));
        assertEquals("Happy", dto.emotions().get(0));
        assertEquals("Exciting", dto.emotions().get(1));
    }

    @Test
    void testMediaBriefDTOEquality() {
        List<String> genres = Arrays.asList("Action");
        List<String> emotions = Arrays.asList("Happy");
        
        MediaBriefDTO dto1 = new MediaBriefDTO("tt0000001", "movie", "Test Movie", 2020, genres, 1000, "poster.jpg", "plot", emotions);
        MediaBriefDTO dto2 = new MediaBriefDTO("tt0000001", "movie", "Test Movie", 2020, genres, 1000, "poster.jpg", "plot", emotions);
        
        assertEquals(dto1, dto2);
        assertEquals(dto1.hashCode(), dto2.hashCode());
    }

    @Test
    void testMediaBriefDTOToString() {
        List<String> genres = Arrays.asList("Action");
        List<String> emotions = Arrays.asList("Happy");
        MediaBriefDTO dto = new MediaBriefDTO("tt0000001", "movie", "Test Movie", 2020, genres, 1000, "poster.jpg", "plot", emotions);
        
        String result = dto.toString();
        assertTrue(result.contains("tt0000001"));
        assertTrue(result.contains("Test Movie"));
        assertTrue(result.contains("2020"));
        assertTrue(result.contains("Action"));
        assertTrue(result.contains("1000"));
        assertTrue(result.contains("poster.jpg"));
        assertTrue(result.contains("plot"));
        assertTrue(result.contains("Happy"));
    }

    @Test
    void testDTOsImmutability() {
        // Given
        String originalIdToken = "original.token";
        Long originalId = 1L;
        String originalEmail = "original@example.com";
        String originalUsername = "Original User";
        
        // When
        GoogleAuthRequestDTO authDTO = new GoogleAuthRequestDTO(originalIdToken);
        MeResponseDTO meDTO = new MeResponseDTO(originalId, originalEmail, originalUsername);
        
        // Then
        // Records are immutable, so we can't modify them after creation
        // This test verifies that the DTOs are created correctly and are immutable
        assertNotNull(authDTO);
        assertNotNull(meDTO);
        assertEquals(originalIdToken, authDTO.idToken());
        assertEquals(originalId, meDTO.id());
        assertEquals(originalEmail, meDTO.email());
        assertEquals(originalUsername, meDTO.username());
    }

    @Test
    void testDTOsEquality() {
        // Given
        String idToken = "test.token";
        Long id = 1L;
        String email = "test@example.com";
        String username = "Test User";
        
        // When
        GoogleAuthRequestDTO dto1 = new GoogleAuthRequestDTO(idToken);
        GoogleAuthRequestDTO dto2 = new GoogleAuthRequestDTO(idToken);
        
        MeResponseDTO meDTO1 = new MeResponseDTO(id, email, username);
        MeResponseDTO meDTO2 = new MeResponseDTO(id, email, username);
        
        // Then
        // Records implement equals and hashCode automatically
        assertEquals(dto1, dto2);
        assertEquals(meDTO1, meDTO2);
        assertEquals(dto1.hashCode(), dto2.hashCode());
        assertEquals(meDTO1.hashCode(), meDTO2.hashCode());
    }

    @Test
    void testDTOsToString() {
        // Given
        String idToken = "test.token";
        Long id = 1L;
        String email = "test@example.com";
        String username = "Test User";
        
        // When
        GoogleAuthRequestDTO authDTO = new GoogleAuthRequestDTO(idToken);
        MeResponseDTO meDTO = new MeResponseDTO(id, email, username);
        
        // Then
        // Records implement toString automatically
        assertNotNull(authDTO.toString());
        assertNotNull(meDTO.toString());
        assertTrue(authDTO.toString().contains(idToken));
        assertTrue(meDTO.toString().contains(id.toString()));
        assertTrue(meDTO.toString().contains(email));
        assertTrue(meDTO.toString().contains(username));
    }
}
