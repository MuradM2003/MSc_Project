package com.example.backend.service;

import com.example.backend.model.Media;
import com.example.backend.repository.MediaRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RecommendationServiceTest {

    @Mock
    private MediaRepository mediaRepository;

    private RecommendationService recommendationService;

    @BeforeEach
    void setUp() {
        recommendationService = new RecommendationService(mediaRepository);
    }

    @Test
    void testGetRecommendationsWithGenreFilter() {
        // Given
        List<String> genres = Arrays.asList("Action", "Drama");
        List<Media> mockMediaList = createMockMediaList(15);
        Page<Media> mockPage = new PageImpl<>(mockMediaList);
        
        when(mediaRepository.findAll(any(Specification.class), any(PageRequest.class)))
                .thenReturn(mockPage);

        // When
        List<Media> result = recommendationService.getRecommendations(
                genres, null, null, null, null, 1
        );

        // Then
        assertNotNull(result);
        assertEquals(10, result.size()); // PAGE_SIZE is 10
        verify(mediaRepository).findAll(any(Specification.class), eq(PageRequest.of(0, 25000)));
    }

    @Test
    void testGetRecommendationsWithYearFilter() {
        // Given
        List<Integer> years = Arrays.asList(2020, 2021, 2022);
        List<Media> mockMediaList = createMockMediaList(15);
        Page<Media> mockPage = new PageImpl<>(mockMediaList);
        
        when(mediaRepository.findAll(any(Specification.class), any(PageRequest.class)))
                .thenReturn(mockPage);

        // When
        List<Media> result = recommendationService.getRecommendations(
                null, years, null, null, null, 1
        );

        // Then
        assertNotNull(result);
        assertEquals(10, result.size());
        verify(mediaRepository).findAll(any(Specification.class), eq(PageRequest.of(0, 25000)));
    }

    @Test
    void testGetRecommendationsWithPopularityFilter() {
        // Given
        Integer minVotes = 1000;
        Integer maxVotes = 500000;
        List<Media> mockMediaList = createMockMediaList(15);
        Page<Media> mockPage = new PageImpl<>(mockMediaList);
        
        when(mediaRepository.findAll(any(Specification.class), any(PageRequest.class)))
                .thenReturn(mockPage);

        // When
        List<Media> result = recommendationService.getRecommendations(
                null, null, null, minVotes, maxVotes, 1
        );

        // Then
        assertNotNull(result);
        assertEquals(10, result.size());
        verify(mediaRepository).findAll(any(Specification.class), eq(PageRequest.of(0, 25000)));
    }

    @Test
    void testGetRecommendationsWithCombinedFilters() {
        // Given
        List<String> genres = Arrays.asList("Action");
        List<Integer> years = Arrays.asList(2020);
        List<String> moods = Arrays.asList("Exciting");
        Integer minVotes = 1000;
        Integer maxVotes = 500000;
        List<Media> mockMediaList = createMockMediaList(15);
        Page<Media> mockPage = new PageImpl<>(mockMediaList);
        
        when(mediaRepository.findAll(any(Specification.class), any(PageRequest.class)))
                .thenReturn(mockPage);

        // When
        List<Media> result = recommendationService.getRecommendations(
                genres, years, moods, minVotes, maxVotes, 1
        );

        // Then
        assertNotNull(result);
        assertEquals(10, result.size());
        verify(mediaRepository).findAll(any(Specification.class), eq(PageRequest.of(0, 25000)));
    }

    @Test
    void testGetRecommendationsWithDefaultMinVotes() {
        // Given
        List<Media> mockMediaList = createMockMediaList(15);
        Page<Media> mockPage = new PageImpl<>(mockMediaList);
        
        when(mediaRepository.findAll(any(Specification.class), any(PageRequest.class)))
                .thenReturn(mockPage);

        // When
        List<Media> result = recommendationService.getRecommendations(
                null, null, null, null, null, 1
        );

        // Then
        assertNotNull(result);
        assertEquals(10, result.size());
        verify(mediaRepository).findAll(any(Specification.class), eq(PageRequest.of(0, 25000)));
    }

    @Test
    void testGetRecommendationsPagination() {
        // Given
        List<Media> mockMediaList = createMockMediaList(25);
        Page<Media> mockPage = new PageImpl<>(mockMediaList);
        
        when(mediaRepository.findAll(any(Specification.class), any(PageRequest.class)))
                .thenReturn(mockPage);

        // When - Page 1
        List<Media> resultPage1 = recommendationService.getRecommendations(
                null, null, null, null, null, 1
        );
        
        // When - Page 2  
        List<Media> resultPage2 = recommendationService.getRecommendations(
                null, null, null, null, null, 2
        );

        // Then
        assertNotNull(resultPage1);
        assertNotNull(resultPage2);
        assertEquals(10, resultPage1.size());
        assertEquals(10, resultPage2.size());
        
        // Verify different results due to shuffling (this might occasionally fail due to random chance)
        assertNotEquals(resultPage1.get(0).getTconst(), resultPage2.get(0).getTconst());
    }

    @Test
    void testGetRecommendationsEmptyResult() {
        // Given
        List<Media> emptyList = Collections.emptyList();
        Page<Media> emptyPage = new PageImpl<>(emptyList);
        
        when(mediaRepository.findAll(any(Specification.class), any(PageRequest.class)))
                .thenReturn(emptyPage);

        // When
        List<Media> result = recommendationService.getRecommendations(
                Arrays.asList("NonExistentGenre"), null, null, null, null, 1
        );

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetRecommendationsPageOutOfBounds() {
        // Given
        List<Media> mockMediaList = createMockMediaList(5); // Only 5 items, so page 2 should be empty
        Page<Media> mockPage = new PageImpl<>(mockMediaList);
        
        when(mediaRepository.findAll(any(Specification.class), any(PageRequest.class)))
                .thenReturn(mockPage);

        // When
        List<Media> result = recommendationService.getRecommendations(
                null, null, null, null, null, 2
        );

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testRandomizationProducesVariedResults() {
        // Given
        List<Media> mockMediaList = createMockMediaList(100); // Large list to ensure different shuffling
        Page<Media> mockPage = new PageImpl<>(mockMediaList);
        
        when(mediaRepository.findAll(any(Specification.class), any(PageRequest.class)))
                .thenReturn(mockPage);

        // When - Call same request multiple times
        List<Media> result1 = recommendationService.getRecommendations(null, null, null, null, null, 1);
        List<Media> result2 = recommendationService.getRecommendations(null, null, null, null, null, 1);
        List<Media> result3 = recommendationService.getRecommendations(null, null, null, null, null, 1);

        // Then - Results should be different due to shuffling (novelty test)
        assertNotNull(result1);
        assertNotNull(result2);
        assertNotNull(result3);
        assertEquals(10, result1.size());
        assertEquals(10, result2.size());
        assertEquals(10, result3.size());
        
        // At least one result should be different to prove randomization
        boolean hasDifference = false;
        for (int i = 0; i < 10; i++) {
            if (!result1.get(i).getTconst().equals(result2.get(i).getTconst()) ||
                !result2.get(i).getTconst().equals(result3.get(i).getTconst())) {
                hasDifference = true;
                break;
            }
        }
        assertTrue(hasDifference, "Randomization should produce different results for same request");
    }

    @Test
    void testGetRecommendationsWithMoodFilter() {
        // Given
        List<String> moods = Arrays.asList("Happy", "Sad");
        List<Media> mockMediaList = createMockMediaList(15);
        Page<Media> mockPage = new PageImpl<>(mockMediaList);
        
        when(mediaRepository.findAll(any(Specification.class), any(PageRequest.class)))
                .thenReturn(mockPage);

        // When
        List<Media> result = recommendationService.getRecommendations(
                null, null, moods, null, null, 1
        );

        // Then
        assertNotNull(result);
        assertEquals(10, result.size());
        verify(mediaRepository).findAll(any(Specification.class), eq(PageRequest.of(0, 25000)));
    }

    @Test
    void testGetRecommendationsWithEmptyFilters() {
        // Given
        List<Media> mockMediaList = createMockMediaList(15);
        Page<Media> mockPage = new PageImpl<>(mockMediaList);
        
        when(mediaRepository.findAll(any(Specification.class), any(PageRequest.class)))
                .thenReturn(mockPage);

        // When
        List<Media> result = recommendationService.getRecommendations(
                Collections.emptyList(), Collections.emptyList(), Collections.emptyList(), null, null, 1
        );

        // Then
        assertNotNull(result);
        assertEquals(10, result.size());
        verify(mediaRepository).findAll(any(Specification.class), eq(PageRequest.of(0, 25000)));
    }

    private List<Media> createMockMediaList(int size) {
        List<Media> mediaList = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            Media media = Media.builder()
                    .tconst("tt" + String.format("%07d", i))
                    .primaryTitle("Test Movie " + i)
                    .year(2020 + (i % 3))
                    .genres("[\"Action\", \"Drama\"]")
                    .numVotes(1000 + i * 100)
                    .predictedEmotions("[\"Happy\", \"Exciting\"]")
                    .plotSummary("Test plot " + i)
                    .posterUrl("http://example.com/poster" + i + ".jpg")
                    .build();
            mediaList.add(media);
        }
        return mediaList;
    }
}
