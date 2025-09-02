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
        List<Media> mockMediaList = createMockMediaList(25); // More than page size
        Page<Media> mockPage = new PageImpl<>(mockMediaList);
        
        when(mediaRepository.findAll(any(Specification.class), eq(PageRequest.of(0, 25000))))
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
        
        // Verify different results due to shuffling and pagination
        // Note: This test might occasionally fail due to random chance in shuffling
        // In a real scenario, we'd use a fixed seed for deterministic testing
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

    // NEW TESTS FOR BETTER COVERAGE

    @Test
    void testGetRecommendationsWithNullFilters() {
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
    void testGetRecommendationsWithZeroMinVotes() {
        // Given
        List<Media> mockMediaList = createMockMediaList(15);
        Page<Media> mockPage = new PageImpl<>(mockMediaList);
        
        when(mediaRepository.findAll(any(Specification.class), any(PageRequest.class)))
                .thenReturn(mockPage);

        // When
        List<Media> result = recommendationService.getRecommendations(
                null, null, null, 0, null, 1
        );

        // Then
        assertNotNull(result);
        assertEquals(10, result.size());
        verify(mediaRepository).findAll(any(Specification.class), eq(PageRequest.of(0, 25000)));
    }

    @Test
    void testGetRecommendationsWithVeryHighMinVotes() {
        // Given
        List<Media> mockMediaList = createMockMediaList(15);
        Page<Media> mockPage = new PageImpl<>(mockMediaList);
        
        when(mediaRepository.findAll(any(Specification.class), any(PageRequest.class)))
                .thenReturn(mockPage);

        // When
        List<Media> result = recommendationService.getRecommendations(
                null, null, null, 1000000, null, 1
        );

        // Then
        assertNotNull(result);
        assertEquals(10, result.size());
        verify(mediaRepository).findAll(any(Specification.class), eq(PageRequest.of(0, 25000)));
    }

    @Test
    void testGetRecommendationsWithVeryLowMaxVotes() {
        // Given
        List<Media> mockMediaList = createMockMediaList(15);
        Page<Media> mockPage = new PageImpl<>(mockMediaList);
        
        when(mediaRepository.findAll(any(Specification.class), any(PageRequest.class)))
                .thenReturn(mockPage);

        // When
        List<Media> result = recommendationService.getRecommendations(
                null, null, null, null, 100, 1
        );

        // Then
        assertNotNull(result);
        assertEquals(10, result.size());
        verify(mediaRepository).findAll(any(Specification.class), eq(PageRequest.of(0, 25000)));
    }

    @Test
    void testGetRecommendationsWithSingleGenre() {
        // Given
        List<String> singleGenre = Collections.singletonList("Action");
        List<Media> mockMediaList = createMockMediaList(15);
        Page<Media> mockPage = new PageImpl<>(mockMediaList);
        
        when(mediaRepository.findAll(any(Specification.class), any(PageRequest.class)))
                .thenReturn(mockPage);

        // When
        List<Media> result = recommendationService.getRecommendations(
                singleGenre, null, null, null, null, 1
        );

        // Then
        assertNotNull(result);
        assertEquals(10, result.size());
        verify(mediaRepository).findAll(any(Specification.class), eq(PageRequest.of(0, 25000)));
    }

    @Test
    void testGetRecommendationsWithSingleYear() {
        // Given
        List<Integer> singleYear = Collections.singletonList(2020);
        List<Media> mockMediaList = createMockMediaList(15);
        Page<Media> mockPage = new PageImpl<>(mockMediaList);
        
        when(mediaRepository.findAll(any(Specification.class), any(PageRequest.class)))
                .thenReturn(mockPage);

        // When
        List<Media> result = recommendationService.getRecommendations(
                null, singleYear, null, null, null, 1
        );

        // Then
        assertNotNull(result);
        assertEquals(10, result.size());
        verify(mediaRepository).findAll(any(Specification.class), eq(PageRequest.of(0, 25000)));
    }

    @Test
    void testGetRecommendationsWithSingleMood() {
        // Given
        List<String> singleMood = Collections.singletonList("Happy");
        List<Media> mockMediaList = createMockMediaList(15);
        Page<Media> mockPage = new PageImpl<>(mockMediaList);
        
        when(mediaRepository.findAll(any(Specification.class), any(PageRequest.class)))
                .thenReturn(mockPage);

        // When
        List<Media> result = recommendationService.getRecommendations(
                null, null, singleMood, null, null, 1
        );

        // Then
        assertNotNull(result);
        assertEquals(10, result.size());
        verify(mediaRepository).findAll(any(Specification.class), eq(PageRequest.of(0, 25000)));
    }

    @Test
    void testGetRecommendationsWithPageZero() {
        // Given
        List<Media> mockMediaList = createMockMediaList(15);
        Page<Media> mockPage = new PageImpl<>(mockMediaList);
        
        when(mediaRepository.findAll(any(Specification.class), any(PageRequest.class)))
                .thenReturn(mockPage);

        // When
        List<Media> result = recommendationService.getRecommendations(
                null, null, null, null, null, 0
        );

        // Then
        assertNotNull(result);
        assertEquals(10, result.size());
        verify(mediaRepository).findAll(any(Specification.class), eq(PageRequest.of(0, 25000)));
    }

    @Test
    void testGetRecommendationsWithNegativePage() {
        // Given
        List<Media> mockMediaList = createMockMediaList(15);
        Page<Media> mockPage = new PageImpl<>(mockMediaList);
        
        when(mediaRepository.findAll(any(Specification.class), any(PageRequest.class)))
                .thenReturn(mockPage);

        // When
        List<Media> result = recommendationService.getRecommendations(
                null, null, null, null, null, -1
        );

        // Then
        assertNotNull(result);
        assertEquals(10, result.size());
        verify(mediaRepository).findAll(any(Specification.class), eq(PageRequest.of(0, 25000)));
    }

    @Test
    void testGetRecommendationsWithVeryHighPage() {
        // Given
        List<Media> mockMediaList = createMockMediaList(5); // Only 5 items
        Page<Media> mockPage = new PageImpl<>(mockMediaList);
        
        when(mediaRepository.findAll(any(Specification.class), any(PageRequest.class)))
                .thenReturn(mockPage);

        // When
        List<Media> result = recommendationService.getRecommendations(
                null, null, null, null, null, 100
        );

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty()); // Should be empty for very high page number
    }

    @Test
    void testGetRecommendationsWithExactPageSize() {
        // Given
        List<Media> mockMediaList = createMockMediaList(10); // Exactly PAGE_SIZE items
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
    void testGetRecommendationsWithLessThanPageSize() {
        // Given
        List<Media> mockMediaList = createMockMediaList(7); // Less than PAGE_SIZE items
        Page<Media> mockPage = new PageImpl<>(mockMediaList);
        
        when(mediaRepository.findAll(any(Specification.class), any(PageRequest.class)))
                .thenReturn(mockPage);

        // When
        List<Media> result = recommendationService.getRecommendations(
                null, null, null, null, null, 1
        );

        // Then
        assertNotNull(result);
        assertEquals(7, result.size()); // Should return all available items
        verify(mediaRepository).findAll(any(Specification.class), eq(PageRequest.of(0, 25000)));
    }

    @Test
    void testGetRecommendationsWithMixedFilterTypes() {
        // Given - Mix of null, empty, and populated filters
        List<String> genres = Arrays.asList("Action");
        List<Integer> years = null;
        List<String> moods = Collections.emptyList();
        Integer minVotes = 1000;
        Integer maxVotes = null;
        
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

    private List<Media> createMockMediaList(int size) {
        return createMockMediaListWithOffset(size, 0);
    }

    private List<Media> createMockMediaListWithOffset(int size, int offset) {
        List<Media> mediaList = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            int index = i + offset;
            Media media = Media.builder()
                    .tconst("tt" + String.format("%07d", index))
                    .primaryTitle("Test Movie " + index)
                    .year(2020 + (index % 3))
                    .genres("[\"Action\", \"Drama\"]")
                    .numVotes(1000 + index * 100)
                    .predictedEmotions("[\"Happy\", \"Exciting\"]")
                    .plotSummary("Test plot " + index)
                    .posterUrl("http://example.com/poster" + index + ".jpg")
                    .build();
            mediaList.add(media);
        }
        return mediaList;
    }
}
