package com.example.backend.service;

import com.example.backend.dto.MediaBriefDTO;
import com.example.backend.model.Media;

import com.example.backend.repository.LikeRepository;
import com.example.backend.repository.MediaRepository;
import com.example.backend.repository.UserRepository;
import com.example.backend.repository.WatchlistRepository;
import com.example.backend.util.AuthUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserMediaServiceTest {

    @Mock
    private UserRepository userRepository;
    
    @Mock
    private MediaRepository mediaRepository;
    
    @Mock
    private LikeRepository likeRepository;
    
    @Mock
    private WatchlistRepository watchlistRepository;

    private UserMediaService userMediaService;

    @BeforeEach
    void setUp() {
        userMediaService = new UserMediaService(userRepository, mediaRepository, likeRepository, watchlistRepository);
    }

    @Test
    void testGetSimilarTasteRecommendationsWithCommonLikes() {
        // Given - User has similar taste with other users
        Long currentUserId = 1L;
        List<Media> mockRecommendations = createMockMediaList(10);
        
        try (MockedStatic<AuthUser> authUserMock = mockStatic(AuthUser.class)) {
            authUserMock.when(AuthUser::id).thenReturn(currentUserId);
            
            when(likeRepository.findSimilarTasteRecommendations(currentUserId))
                    .thenReturn(mockRecommendations);

            // When
            List<MediaBriefDTO> result = userMediaService.getSimilarTasteRecommendations();

            // Then
            assertNotNull(result);
            assertEquals(10, result.size());
            
            // Verify the algorithm was called with correct user ID
            verify(likeRepository).findSimilarTasteRecommendations(currentUserId);
            
            // Verify media properties are correctly mapped
            MediaBriefDTO firstRecommendation = result.get(0);
            assertNotNull(firstRecommendation.tconst());
            assertNotNull(firstRecommendation.primaryTitle());
            assertNotNull(firstRecommendation.year());
            assertNotNull(firstRecommendation.genres());
            assertNotNull(firstRecommendation.numVotes());
        }
    }

    @Test
    void testGetSimilarTasteRecommendationsWithNoCommonLikes() {
        // Given - User has no similar taste with other users (no common likes)
        Long currentUserId = 2L;
        List<Media> emptyRecommendations = Collections.emptyList();
        
        try (MockedStatic<AuthUser> authUserMock = mockStatic(AuthUser.class)) {
            authUserMock.when(AuthUser::id).thenReturn(currentUserId);
            
            when(likeRepository.findSimilarTasteRecommendations(currentUserId))
                    .thenReturn(emptyRecommendations);

            // When
            List<MediaBriefDTO> result = userMediaService.getSimilarTasteRecommendations();

            // Then
            assertNotNull(result);
            assertTrue(result.isEmpty());
            
            // Verify the algorithm was still called
            verify(likeRepository).findSimilarTasteRecommendations(currentUserId);
        }
    }

    @Test
    void testGetSimilarTasteRecommendationsLimitedToTen() {
        // Given - More than 10 recommendations available
        Long currentUserId = 3L;
        List<Media> manyRecommendations = createMockMediaList(25);
        
        try (MockedStatic<AuthUser> authUserMock = mockStatic(AuthUser.class)) {
            authUserMock.when(AuthUser::id).thenReturn(currentUserId);
            
            when(likeRepository.findSimilarTasteRecommendations(currentUserId))
                    .thenReturn(manyRecommendations);

            // When
            List<MediaBriefDTO> result = userMediaService.getSimilarTasteRecommendations();

            // Then
            assertNotNull(result);
            assertEquals(10, result.size()); // Should be limited to 10
            
            verify(likeRepository).findSimilarTasteRecommendations(currentUserId);
        }
    }

    @Test
    void testGetSimilarTasteRecommendationsRandomization() {
        // Given - Same user requests recommendations multiple times
        Long currentUserId = 4L;
        List<Media> recommendations = createMockMediaList(20);
        
        try (MockedStatic<AuthUser> authUserMock = mockStatic(AuthUser.class)) {
            authUserMock.when(AuthUser::id).thenReturn(currentUserId);
            
            when(likeRepository.findSimilarTasteRecommendations(currentUserId))
                    .thenReturn(new ArrayList<>(recommendations));

            // When - Call the method multiple times
            List<MediaBriefDTO> result1 = userMediaService.getSimilarTasteRecommendations();
            
            // Reset mock to return fresh list for second call
            when(likeRepository.findSimilarTasteRecommendations(currentUserId))
                    .thenReturn(new ArrayList<>(recommendations));
            List<MediaBriefDTO> result2 = userMediaService.getSimilarTasteRecommendations();

            // Then - Results should be different due to shuffling
            assertNotNull(result1);
            assertNotNull(result2);
            assertEquals(10, result1.size());
            assertEquals(10, result2.size());
            
            // At least one item should be different due to randomization
            // Note: This test might occasionally fail due to random chance, but it's very unlikely
            // We verify this by checking that the two results are not identical
            assertNotEquals(result1, result2, "Results should be different due to shuffling");
            
            verify(likeRepository, times(2)).findSimilarTasteRecommendations(currentUserId);
        }
    }

    @Test
    void testGetSimilarTasteRecommendationsUnauthorizedUser() {
        // Given - No authenticated user
        try (MockedStatic<AuthUser> authUserMock = mockStatic(AuthUser.class)) {
            authUserMock.when(AuthUser::id).thenReturn(null);

            // When & Then - Should throw runtime exception
            assertThrows(RuntimeException.class, () -> {
                userMediaService.getSimilarTasteRecommendations();
            });
            
            // Verify repository method was never called
            verify(likeRepository, never()).findSimilarTasteRecommendations(any());
        }
    }

    @Test
    void testGetSimilarTasteRecommendationsWithMixedGenres() {
        // Given - Recommendations with different genres
        Long currentUserId = 5L;
        List<Media> mixedGenreRecommendations = Arrays.asList(
                createMediaWithGenres("tt0000001", "[\"Action\", \"Drama\"]"),
                createMediaWithGenres("tt0000002", "[\"Comedy\", \"Romance\"]"),
                createMediaWithGenres("tt0000003", "[\"Horror\", \"Thriller\"]")
        );
        
        try (MockedStatic<AuthUser> authUserMock = mockStatic(AuthUser.class)) {
            authUserMock.when(AuthUser::id).thenReturn(currentUserId);
            
            when(likeRepository.findSimilarTasteRecommendations(currentUserId))
                    .thenReturn(mixedGenreRecommendations);

            // When
            List<MediaBriefDTO> result = userMediaService.getSimilarTasteRecommendations();

            // Then
            assertNotNull(result);
            assertEquals(3, result.size());
            
            // Verify genres are properly parsed
            for (MediaBriefDTO recommendation : result) {
                assertNotNull(recommendation.genres());
                assertFalse(recommendation.genres().isEmpty());
            }
            
            verify(likeRepository).findSimilarTasteRecommendations(currentUserId);
        }
    }

    @Test
    void testGetSimilarTasteRecommendationsWithPopularityOrdering() {
        // Given - Recommendations should be ordered by popularity (numVotes)
        Long currentUserId = 6L;
        List<Media> popularityOrderedRecommendations = Arrays.asList(
                createMediaWithVotes("tt0000001", 10000), // Most popular
                createMediaWithVotes("tt0000002", 5000),
                createMediaWithVotes("tt0000003", 1000)   // Least popular
        );
        
        try (MockedStatic<AuthUser> authUserMock = mockStatic(AuthUser.class)) {
            authUserMock.when(AuthUser::id).thenReturn(currentUserId);
            
            when(likeRepository.findSimilarTasteRecommendations(currentUserId))
                    .thenReturn(popularityOrderedRecommendations);

            // When
            List<MediaBriefDTO> result = userMediaService.getSimilarTasteRecommendations();

            // Then
            assertNotNull(result);
            assertEquals(3, result.size());
            
            // Note: Order might be shuffled, but all items should be present
            List<String> resultTconsts = result.stream().map(MediaBriefDTO::tconst).toList();
            assertTrue(resultTconsts.contains("tt0000001"));
            assertTrue(resultTconsts.contains("tt0000002"));
            assertTrue(resultTconsts.contains("tt0000003"));
            
            verify(likeRepository).findSimilarTasteRecommendations(currentUserId);
        }
    }

    @Test
    void testGetSimilarTasteRecommendationsExcludesAlreadyLiked() {
        // Given - The SQL query should already exclude films the user has liked
        // This test verifies the service processes the pre-filtered results correctly
        Long currentUserId = 7L;
        List<Media> filteredRecommendations = createMockMediaList(5);
        
        try (MockedStatic<AuthUser> authUserMock = mockStatic(AuthUser.class)) {
            authUserMock.when(AuthUser::id).thenReturn(currentUserId);
            
            when(likeRepository.findSimilarTasteRecommendations(currentUserId))
                    .thenReturn(filteredRecommendations);

            // When
            List<MediaBriefDTO> result = userMediaService.getSimilarTasteRecommendations();

            // Then
            assertNotNull(result);
            assertEquals(5, result.size());
            
            // Verify all results are unique
            List<String> tconsts = result.stream().map(MediaBriefDTO::tconst).toList();
            assertEquals(tconsts.size(), tconsts.stream().distinct().count());
            
            verify(likeRepository).findSimilarTasteRecommendations(currentUserId);
        }
    }

    private List<Media> createMockMediaList(int size) {
        List<Media> mediaList = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            Media media = Media.builder()
                    .tconst("tt" + String.format("%07d", i))
                    .primaryTitle("Similar Taste Movie " + i)
                    .year(2020 + (i % 5))
                    .genres("[\"Action\", \"Drama\"]")
                    .numVotes(1000 + i * 100)
                    .predictedEmotions("[\"Exciting\", \"Dramatic\"]")
                    .plotSummary("Plot for similar taste movie " + i)
                    .posterUrl("http://example.com/poster" + i + ".jpg")
                    .build();
            mediaList.add(media);
        }
        return mediaList;
    }

    private Media createMediaWithGenres(String tconst, String genres) {
        return Media.builder()
                .tconst(tconst)
                .primaryTitle("Test Movie")
                .year(2020)
                .genres(genres)
                .numVotes(5000)
                .predictedEmotions("[\"Happy\"]")
                .plotSummary("Test plot")
                .posterUrl("http://example.com/poster.jpg")
                .build();
    }

    private Media createMediaWithVotes(String tconst, Integer votes) {
        return Media.builder()
                .tconst(tconst)
                .primaryTitle("Test Movie")
                .year(2020)
                .genres("[\"Action\"]")
                .numVotes(votes)
                .predictedEmotions("[\"Exciting\"]")
                .plotSummary("Test plot")
                .posterUrl("http://example.com/poster.jpg")
                .build();
    }
}
