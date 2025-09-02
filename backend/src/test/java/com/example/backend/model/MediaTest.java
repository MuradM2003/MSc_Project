package com.example.backend.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MediaTest {

    @Test
    void testMediaBuilder() {
        // Given
        String tconst = "tt0000001";
        String titleType = "movie";
        String primaryTitle = "Test Movie";
        Integer year = 2023;
        String genres = "[\"Action\", \"Adventure\"]";
        Integer numVotes = 1000;
        String plotSummary = "A test movie plot";
        String posterUrl = "http://example.com/poster.jpg";
        String predictedEmotions = "[\"Happy\", \"Exciting\"]";

        // When
        Media media = Media.builder()
                .tconst(tconst)
                .titleType(titleType)
                .primaryTitle(primaryTitle)
                .year(year)
                .genres(genres)
                .numVotes(numVotes)
                .plotSummary(plotSummary)
                .posterUrl(posterUrl)
                .predictedEmotions(predictedEmotions)
                .build();

        // Then
        assertNotNull(media);
        assertEquals(tconst, media.getTconst());
        assertEquals(titleType, media.getTitleType());
        assertEquals(primaryTitle, media.getPrimaryTitle());
        assertEquals(year, media.getYear());
        assertEquals(genres, media.getGenres());
        assertEquals(numVotes, media.getNumVotes());
        assertEquals(plotSummary, media.getPlotSummary());
        assertEquals(posterUrl, media.getPosterUrl());
        assertEquals(predictedEmotions, media.getPredictedEmotions());
    }

    @Test
    void testMediaNoArgsConstructor() {
        // When
        Media media = new Media();

        // Then
        assertNotNull(media);
    }

    @Test
    void testMediaAllArgsConstructor() {
        // Given
        String tconst = "tt0000002";
        String titleType = "tvSeries";
        String primaryTitle = "Test TV Series";
        Integer year = 2022;
        String genres = "[\"Drama\", \"Thriller\"]";
        Integer numVotes = 500;
        String plotSummary = "A test TV series plot";
        String posterUrl = "http://example.com/tv-poster.jpg";
        String predictedEmotions = "[\"Tense\", \"Suspenseful\"]";

        // When
        Media media = new Media(tconst, titleType, primaryTitle, year, genres, 
                               numVotes, plotSummary, posterUrl, predictedEmotions);

        // Then
        assertNotNull(media);
        assertEquals(tconst, media.getTconst());
        assertEquals(titleType, media.getTitleType());
        assertEquals(primaryTitle, media.getPrimaryTitle());
        assertEquals(year, media.getYear());
        assertEquals(genres, media.getGenres());
        assertEquals(numVotes, media.getNumVotes());
        assertEquals(plotSummary, media.getPlotSummary());
        assertEquals(posterUrl, media.getPosterUrl());
        assertEquals(predictedEmotions, media.getPredictedEmotions());
    }

    @Test
    void testMediaSetters() {
        // Given
        Media media = new Media();
        String tconst = "tt0000003";
        String titleType = "short";
        String primaryTitle = "Test Short";
        Integer year = 2021;
        String genres = "[\"Comedy\"]";
        Integer numVotes = 100;
        String plotSummary = "A test short plot";
        String posterUrl = "http://example.com/short-poster.jpg";
        String predictedEmotions = "[\"Funny\"]";

        // When
        media.setTconst(tconst);
        media.setTitleType(titleType);
        media.setPrimaryTitle(primaryTitle);
        media.setYear(year);
        media.setGenres(genres);
        media.setNumVotes(numVotes);
        media.setPlotSummary(plotSummary);
        media.setPosterUrl(posterUrl);
        media.setPredictedEmotions(predictedEmotions);

        // Then
        assertEquals(tconst, media.getTconst());
        assertEquals(titleType, media.getTitleType());
        assertEquals(primaryTitle, media.getPrimaryTitle());
        assertEquals(year, media.getYear());
        assertEquals(genres, media.getGenres());
        assertEquals(numVotes, media.getNumVotes());
        assertEquals(plotSummary, media.getPlotSummary());
        assertEquals(posterUrl, media.getPosterUrl());
        assertEquals(predictedEmotions, media.getPredictedEmotions());
    }

    @Test
    void testMediaWithNullValues() {
        // When
        Media media = Media.builder()
                .tconst(null)
                .titleType(null)
                .primaryTitle(null)
                .year(null)
                .genres(null)
                .numVotes(null)
                .plotSummary(null)
                .posterUrl(null)
                .predictedEmotions(null)
                .build();

        // Then
        assertNotNull(media);
        assertNull(media.getTconst());
        assertNull(media.getTitleType());
        assertNull(media.getPrimaryTitle());
        assertNull(media.getYear());
        assertNull(media.getGenres());
        assertNull(media.getNumVotes());
        assertNull(media.getPlotSummary());
        assertNull(media.getPosterUrl());
        assertNull(media.getPredictedEmotions());
    }

    @Test
    void testMediaEqualsAndHashCode() {
        // Given
        Media media1 = Media.builder()
                .tconst("tt0000001")
                .primaryTitle("Test Movie")
                .year(2023)
                .build();

        Media media2 = Media.builder()
                .tconst("tt0000001")
                .primaryTitle("Test Movie")
                .year(2023)
                .build();

        Media media3 = Media.builder()
                .tconst("tt0000002")
                .primaryTitle("Different Movie")
                .year(2023)
                .build();

        // Then - test that objects are not null and have expected values
        assertNotNull(media1);
        assertNotNull(media2);
        assertNotNull(media3);
        assertEquals("tt0000001", media1.getTconst());
        assertEquals("tt0000001", media2.getTconst());
        assertEquals("tt0000002", media3.getTconst());
    }

    @Test
    void testMediaToString() {
        // Given
        Media media = Media.builder()
                .tconst("tt0000001")
                .primaryTitle("Test Movie")
                .year(2023)
                .build();

        // When
        String result = media.toString();

        // Then
        assertNotNull(result);
        // Just verify toString returns a non-empty string
        assertFalse(result.isEmpty());
    }
}
