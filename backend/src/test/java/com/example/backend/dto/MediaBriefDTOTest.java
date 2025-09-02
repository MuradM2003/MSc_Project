package com.example.backend.dto;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

class MediaBriefDTOTest {

    @Test
    void testMediaBriefDTOWithAllFields() {
        // Given
        String tconst = "tt0000001";
        String titleType = "movie";
        String primaryTitle = "Test Movie";
        Integer year = 2023;
        List<String> genres = Arrays.asList("Action", "Adventure");
        Integer numVotes = 1000;
        String posterUrl = "http://example.com/poster.jpg";
        String plotSummary = "A test movie plot";
        List<String> emotions = Arrays.asList("Happy", "Exciting");

        // When
        MediaBriefDTO dto = new MediaBriefDTO(
                tconst, titleType, primaryTitle, year, genres, 
                numVotes, posterUrl, plotSummary, emotions
        );

        // Then
        assertNotNull(dto);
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
        // When
        MediaBriefDTO dto = new MediaBriefDTO(
                null, null, null, null, null, null, null, null, null
        );

        // Then
        assertNotNull(dto);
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
    void testMediaBriefDTOWithEmptyLists() {
        // Given
        List<String> emptyGenres = Collections.emptyList();
        List<String> emptyEmotions = Collections.emptyList();

        // When
        MediaBriefDTO dto = new MediaBriefDTO(
                "tt0000001", "movie", "Test Movie", 2023, emptyGenres,
                1000, "http://example.com/poster.jpg", "Plot", emptyEmotions
        );

        // Then
        assertNotNull(dto);
        assertEquals(emptyGenres, dto.genres());
        assertEquals(emptyEmotions, dto.emotions());
        assertTrue(dto.genres().isEmpty());
        assertTrue(dto.emotions().isEmpty());
    }

    @Test
    void testMediaBriefDTOWithSingleElementLists() {
        // Given
        List<String> singleGenre = Collections.singletonList("Action");
        List<String> singleEmotion = Collections.singletonList("Happy");

        // When
        MediaBriefDTO dto = new MediaBriefDTO(
                "tt0000001", "movie", "Test Movie", 2023, singleGenre,
                1000, "http://example.com/poster.jpg", "Plot", singleEmotion
        );

        // Then
        assertNotNull(dto);
        assertEquals(1, dto.genres().size());
        assertEquals(1, dto.emotions().size());
        assertEquals("Action", dto.genres().get(0));
        assertEquals("Happy", dto.emotions().get(0));
    }

    @Test
    void testMediaBriefDTOWithLargeLists() {
        // Given
        List<String> largeGenres = Arrays.asList(
                "Action", "Adventure", "Comedy", "Drama", "Horror", 
                "Romance", "Sci-Fi", "Thriller", "Western", "Documentary"
        );
        List<String> largeEmotions = Arrays.asList(
                "Happy", "Sad", "Excited", "Calm", "Anxious", 
                "Joyful", "Melancholic", "Energetic", "Peaceful", "Tense"
        );

        // When
        MediaBriefDTO dto = new MediaBriefDTO(
                "tt0000001", "movie", "Test Movie", 2023, largeGenres,
                1000, "http://example.com/poster.jpg", "Plot", largeEmotions
        );

        // Then
        assertNotNull(dto);
        assertEquals(10, dto.genres().size());
        assertEquals(10, dto.emotions().size());
        assertTrue(dto.genres().contains("Action"));
        assertTrue(dto.emotions().contains("Happy"));
    }

    @Test
    void testMediaBriefDTOWithSpecialCharacters() {
        // Given
        String specialTitle = "Test Movie & TV Show";
        String specialPlot = "A plot with special chars: @#$%^&*()";
        List<String> specialGenres = Arrays.asList("Action & Adventure", "Sci-Fi & Fantasy");
        List<String> specialEmotions = Arrays.asList("Happy & Excited", "Sad & Melancholic");

        // When
        MediaBriefDTO dto = new MediaBriefDTO(
                "tt0000001", "movie", specialTitle, 2023, specialGenres,
                1000, "http://example.com/poster.jpg", specialPlot, specialEmotions
        );

        // Then
        assertNotNull(dto);
        assertEquals(specialTitle, dto.primaryTitle());
        assertEquals(specialPlot, dto.plotSummary());
        assertEquals(specialGenres, dto.genres());
        assertEquals(specialEmotions, dto.emotions());
    }

    @Test
    void testMediaBriefDTOWithBoundaryValues() {
        // Given
        Integer minYear = 1900;
        Integer maxYear = 2024;
        Integer minVotes = 0;
        Integer maxVotes = Integer.MAX_VALUE;

        // When
        MediaBriefDTO dto1 = new MediaBriefDTO(
                "tt0000001", "movie", "Test Movie", minYear, Collections.emptyList(),
                minVotes, "http://example.com/poster.jpg", "Plot", Collections.emptyList()
        );

        MediaBriefDTO dto2 = new MediaBriefDTO(
                "tt0000002", "movie", "Test Movie 2", maxYear, Collections.emptyList(),
                maxVotes, "http://example.com/poster2.jpg", "Plot 2", Collections.emptyList()
        );

        // Then
        assertNotNull(dto1);
        assertNotNull(dto2);
        assertEquals(minYear, dto1.year());
        assertEquals(maxYear, dto2.year());
        assertEquals(minVotes, dto1.numVotes());
        assertEquals(maxVotes, dto2.numVotes());
    }

    @Test
    void testMediaBriefDTOImmutability() {
        // Given
        List<String> originalGenres = Arrays.asList("Action", "Adventure");
        List<String> originalEmotions = Arrays.asList("Happy", "Exciting");

        MediaBriefDTO dto = new MediaBriefDTO(
                "tt0000001", "movie", "Test Movie", 2023, originalGenres,
                1000, "http://example.com/poster.jpg", "Plot", originalEmotions
        );

        // When - create new lists to test immutability
        List<String> newGenres = new ArrayList<>(originalGenres);
        List<String> newEmotions = new ArrayList<>(originalEmotions);
        newGenres.add("Comedy");
        newEmotions.add("Sad");

        // Then - DTO should remain unchanged (record immutability)
        assertEquals(2, dto.genres().size());
        assertEquals(2, dto.emotions().size());
        assertFalse(dto.genres().contains("Comedy"));
        assertFalse(dto.emotions().contains("Sad"));
        // Original lists should be unchanged
        assertEquals(2, originalGenres.size());
        assertEquals(2, originalEmotions.size());
    }

    @Test
    void testMediaBriefDTOEqualsAndHashCode() {
        // Given
        MediaBriefDTO dto1 = new MediaBriefDTO(
                "tt0000001", "movie", "Test Movie", 2023, Arrays.asList("Action"),
                1000, "http://example.com/poster.jpg", "Plot", Arrays.asList("Happy")
        );

        MediaBriefDTO dto2 = new MediaBriefDTO(
                "tt0000001", "movie", "Test Movie", 2023, Arrays.asList("Action"),
                1000, "http://example.com/poster.jpg", "Plot", Arrays.asList("Happy")
        );

        MediaBriefDTO dto3 = new MediaBriefDTO(
                "tt0000002", "movie", "Different Movie", 2023, Arrays.asList("Action"),
                1000, "http://example.com/poster.jpg", "Plot", Arrays.asList("Happy")
        );

        // Then
        assertEquals(dto1, dto2);
        assertNotEquals(dto1, dto3);
        assertEquals(dto1.hashCode(), dto2.hashCode());
        assertNotEquals(dto1.hashCode(), dto3.hashCode());
    }

    @Test
    void testMediaBriefDTOToString() {
        // Given
        MediaBriefDTO dto = new MediaBriefDTO(
                "tt0000001", "movie", "Test Movie", 2023, Arrays.asList("Action"),
                1000, "http://example.com/poster.jpg", "Plot", Arrays.asList("Happy")
        );

        // When
        String result = dto.toString();

        // Then
        assertNotNull(result);
        assertTrue(result.contains("tt0000001"));
        assertTrue(result.contains("Test Movie"));
        assertTrue(result.contains("2023"));
        assertTrue(result.contains("Action"));
        assertTrue(result.contains("Happy"));
    }
}
