package com.example.backend.controller;

import com.example.backend.dto.LikeViewDTO;
import com.example.backend.dto.MediaBriefDTO;
import com.example.backend.dto.WatchlistViewDTO;
import com.example.backend.service.UserMediaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserMediaControllerTest {

    @Mock
    private UserMediaService userMediaService;

    private UserMediaController userMediaController;

    @BeforeEach
    void setUp() {
        userMediaController = new UserMediaController(userMediaService);
    }

    @Test
    void testLikeMedia() {
        // Given
        String mediaId = "tt0000001";
        
        // When
        ResponseEntity<Void> result = userMediaController.like(mediaId);
        
        // Then
        assertNotNull(result);
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertNull(result.getBody());
        
        verify(userMediaService).like(mediaId);
    }

    @Test
    void testLikeMediaWithDifferentId() {
        // Given
        String mediaId = "tt9999999";
        
        // When
        ResponseEntity<Void> result = userMediaController.like(mediaId);
        
        // Then
        assertNotNull(result);
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertNull(result.getBody());
        
        verify(userMediaService).like(mediaId);
    }

    @Test
    void testUnlikeMedia() {
        // Given
        String mediaId = "tt0000001";
        
        // When
        ResponseEntity<Void> result = userMediaController.unlike(mediaId);
        
        // Then
        assertNotNull(result);
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertNull(result.getBody());
        
        verify(userMediaService).unlike(mediaId);
    }

    @Test
    void testUnlikeMediaWithDifferentId() {
        // Given
        String mediaId = "tt9999999";
        
        // When
        ResponseEntity<Void> result = userMediaController.unlike(mediaId);
        
        // Then
        assertNotNull(result);
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertNull(result.getBody());
        
        verify(userMediaService).unlike(mediaId);
    }

    @Test
    void testGetLikes() {
        // Given
        List<LikeViewDTO> mockLikes = Arrays.asList(
                createMockLikeViewDTO("tt0000001", "Movie 1"),
                createMockLikeViewDTO("tt0000002", "Movie 2")
        );
        
        when(userMediaService.listLikesView()).thenReturn(mockLikes);
        
        // When
        List<LikeViewDTO> result = userMediaController.likes();
        
        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("tt0000001", result.get(0).media().tconst());
        assertEquals("Movie 1", result.get(0).media().primaryTitle());
        assertEquals("tt0000002", result.get(1).media().tconst());
        assertEquals("Movie 2", result.get(1).media().primaryTitle());
        
        verify(userMediaService).listLikesView();
    }

    @Test
    void testGetLikesEmpty() {
        // Given
        when(userMediaService.listLikesView()).thenReturn(Collections.emptyList());
        
        // When
        List<LikeViewDTO> result = userMediaController.likes();
        
        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        
        verify(userMediaService).listLikesView();
    }

    @Test
    void testGetWatchlist() {
        // Given
        List<WatchlistViewDTO> mockWatchlist = Arrays.asList(
                createMockWatchlistViewDTO("tt0000001", "Movie 1", 1),
                createMockWatchlistViewDTO("tt0000002", "Movie 2", 2)
        );
        
        when(userMediaService.listWatchlistView()).thenReturn(mockWatchlist);
        
        // When
        List<WatchlistViewDTO> result = userMediaController.getWatchlist();
        
        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("tt0000001", result.get(0).media().tconst());
        assertEquals("Movie 1", result.get(0).media().primaryTitle());
        assertEquals(1, result.get(0).position());
        assertEquals("tt0000002", result.get(1).media().tconst());
        assertEquals("Movie 2", result.get(1).media().primaryTitle());
        assertEquals(2, result.get(1).position());
        
        verify(userMediaService).listWatchlistView();
    }

    @Test
    void testGetWatchlistEmpty() {
        // Given
        when(userMediaService.listWatchlistView()).thenReturn(Collections.emptyList());
        
        // When
        List<WatchlistViewDTO> result = userMediaController.getWatchlist();
        
        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        
        verify(userMediaService).listWatchlistView();
    }

    @Test
    void testAddToWatchlist() {
        // Given
        String mediaId = "tt0000001";
        
        // When
        ResponseEntity<Void> result = userMediaController.addWatchlist(mediaId);
        
        // Then
        assertNotNull(result);
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertNull(result.getBody());
        
        verify(userMediaService).addToWatchlist(mediaId);
    }

    @Test
    void testAddToWatchlistWithDifferentId() {
        // Given
        String mediaId = "tt9999999";
        
        // When
        ResponseEntity<Void> result = userMediaController.addWatchlist(mediaId);
        
        // Then
        assertNotNull(result);
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertNull(result.getBody());
        
        verify(userMediaService).addToWatchlist(mediaId);
    }

    @Test
    void testRemoveFromWatchlist() {
        // Given
        String mediaId = "tt0000001";
        
        // When
        ResponseEntity<Void> result = userMediaController.removeWatchlist(mediaId);
        
        // Then
        assertNotNull(result);
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertNull(result.getBody());
        
        verify(userMediaService).removeFromWatchlist(mediaId);
    }

    @Test
    void testRemoveFromWatchlistWithDifferentId() {
        // Given
        String mediaId = "tt9999999";
        
        // When
        ResponseEntity<Void> result = userMediaController.removeWatchlist(mediaId);
        
        // Then
        assertNotNull(result);
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertNull(result.getBody());
        
        verify(userMediaService).removeFromWatchlist(mediaId);
    }

    @Test
    void testReorderWatchlistSuccess() {
        // Given
        List<String> mediaIds = Arrays.asList("tt0000001", "tt0000002", "tt0000003");
        
        // When
        ResponseEntity<Void> result = userMediaController.reorderWatchlist(mediaIds);
        
        // Then
        assertNotNull(result);
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertNull(result.getBody());
        
        verify(userMediaService).reorderWatchlist(mediaIds);
    }

    @Test
    void testReorderWatchlistWithEmptyList() {
        // Given
        List<String> mediaIds = Collections.emptyList();
        
        // When
        ResponseEntity<Void> result = userMediaController.reorderWatchlist(mediaIds);
        
        // Then
        assertNotNull(result);
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertNull(result.getBody());
        
        verify(userMediaService).reorderWatchlist(mediaIds);
    }

    @Test
    void testReorderWatchlistWithSingleItem() {
        // Given
        List<String> mediaIds = Collections.singletonList("tt0000001");
        
        // When
        ResponseEntity<Void> result = userMediaController.reorderWatchlist(mediaIds);
        
        // Then
        assertNotNull(result);
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertNull(result.getBody());
        
        verify(userMediaService).reorderWatchlist(mediaIds);
    }

    @Test
    void testReorderWatchlistWithException() {
        // Given
        List<String> mediaIds = Arrays.asList("tt0000001", "tt0000002");
        
        doThrow(new RuntimeException("Service error")).when(userMediaService).reorderWatchlist(mediaIds);
        
        // When
        ResponseEntity<Void> result = userMediaController.reorderWatchlist(mediaIds);
        
        // Then
        assertNotNull(result);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, result.getStatusCode());
        assertNull(result.getBody());
        
        verify(userMediaService).reorderWatchlist(mediaIds);
    }

    @Test
    void testReorderWatchlistWithNullList() {
        // Given
        List<String> mediaIds = null;
        
        doThrow(new IllegalArgumentException("Media IDs required"))
                .when(userMediaService).reorderWatchlist(mediaIds);
        
        // When
        ResponseEntity<Void> result = userMediaController.reorderWatchlist(mediaIds);
        
        // Then
        assertNotNull(result);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, result.getStatusCode());
        assertNull(result.getBody());
        
        verify(userMediaService).reorderWatchlist(mediaIds);
    }

    @Test
    void testGetSimilarTasteRecommendations() {
        // Given
        List<MediaBriefDTO> mockRecommendations = Arrays.asList(
                createMockMediaBriefDTO("tt0000001", "Movie 1"),
                createMockMediaBriefDTO("tt0000002", "Movie 2"),
                createMockMediaBriefDTO("tt0000003", "Movie 3")
        );
        
        when(userMediaService.getSimilarTasteRecommendations()).thenReturn(mockRecommendations);
        
        // When
        List<MediaBriefDTO> result = userMediaController.getSimilarTasteRecommendations();
        
        // Then
        assertNotNull(result);
        assertEquals(3, result.size());
        assertEquals("tt0000001", result.get(0).tconst());
        assertEquals("Movie 1", result.get(0).primaryTitle());
        assertEquals("tt0000002", result.get(1).tconst());
        assertEquals("Movie 2", result.get(1).primaryTitle());
        assertEquals("tt0000003", result.get(2).tconst());
        assertEquals("Movie 3", result.get(2).primaryTitle());
        
        verify(userMediaService).getSimilarTasteRecommendations();
    }

    @Test
    void testGetSimilarTasteRecommendationsEmpty() {
        // Given
        when(userMediaService.getSimilarTasteRecommendations()).thenReturn(Collections.emptyList());
        
        // When
        List<MediaBriefDTO> result = userMediaController.getSimilarTasteRecommendations();
        
        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        
        verify(userMediaService).getSimilarTasteRecommendations();
    }

    @Test
    void testConstructor() {
        // Given & When
        UserMediaController controller = new UserMediaController(userMediaService);
        
        // Then
        assertNotNull(controller);
        // Verify the field was set correctly using reflection
        UserMediaService service = (UserMediaService) getFieldValue(controller, "service");
        assertEquals(userMediaService, service);
    }

    @Test
    void testLikeMediaWithSpecialCharacters() {
        // Given
        String mediaId = "tt@#$%^&*()";
        
        // When
        ResponseEntity<Void> result = userMediaController.like(mediaId);
        
        // Then
        assertNotNull(result);
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertNull(result.getBody());
        
        verify(userMediaService).like(mediaId);
    }

    @Test
    void testUnlikeMediaWithSpecialCharacters() {
        // Given
        String mediaId = "tt@#$%^&*()";
        
        // When
        ResponseEntity<Void> result = userMediaController.unlike(mediaId);
        
        // Then
        assertNotNull(result);
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertNull(result.getBody());
        
        verify(userMediaService).unlike(mediaId);
    }

    @Test
    void testAddToWatchlistWithSpecialCharacters() {
        // Given
        String mediaId = "tt@#$%^&*()";
        
        // When
        ResponseEntity<Void> result = userMediaController.addWatchlist(mediaId);
        
        // Then
        assertNotNull(result);
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertNull(result.getBody());
        
        verify(userMediaService).addToWatchlist(mediaId);
    }

    @Test
    void testRemoveFromWatchlistWithSpecialCharacters() {
        // Given
        String mediaId = "tt@#$%^&*()";
        
        // When
        ResponseEntity<Void> result = userMediaController.removeWatchlist(mediaId);
        
        // Then
        assertNotNull(result);
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertNull(result.getBody());
        
        verify(userMediaService).removeFromWatchlist(mediaId);
    }

    @Test
    void testReorderWatchlistWithSpecialCharacters() {
        // Given
        List<String> mediaIds = Arrays.asList("tt@#$%^&*()", "tt!@#$%^&*()");
        
        // When
        ResponseEntity<Void> result = userMediaController.reorderWatchlist(mediaIds);
        
        // Then
        assertNotNull(result);
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertNull(result.getBody());
        
        verify(userMediaService).reorderWatchlist(mediaIds);
    }

    @Test
    void testReorderWatchlistWithMixedIds() {
        // Given
        List<String> mediaIds = Arrays.asList("tt0000001", "tt@#$%^&*()", "tt9999999");
        
        // When
        ResponseEntity<Void> result = userMediaController.reorderWatchlist(mediaIds);
        
        // Then
        assertNotNull(result);
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertNull(result.getBody());
        
        verify(userMediaService).reorderWatchlist(mediaIds);
    }

    // Helper methods to create mock DTOs
    private LikeViewDTO createMockLikeViewDTO(String tconst, String primaryTitle) {
        MediaBriefDTO media = createMockMediaBriefDTO(tconst, primaryTitle);
        return new LikeViewDTO(media, java.time.Instant.now());
    }

    private WatchlistViewDTO createMockWatchlistViewDTO(String tconst, String primaryTitle, int position) {
        MediaBriefDTO media = createMockMediaBriefDTO(tconst, primaryTitle);
        return new WatchlistViewDTO(media, position, java.time.Instant.now());
    }

    private MediaBriefDTO createMockMediaBriefDTO(String tconst, String primaryTitle) {
        List<String> genres = Arrays.asList("Action");
        List<String> emotions = Arrays.asList("Happy");
        return new MediaBriefDTO(tconst, "movie", primaryTitle, 2020, genres, 1000, "poster.jpg", "plot", emotions);
    }

    // Helper method to get field value using reflection
    private Object getFieldValue(Object obj, String fieldName) {
        try {
            java.lang.reflect.Field field = obj.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            return field.get(obj);
        } catch (Exception e) {
            throw new RuntimeException("Failed to get field value", e);
        }
    }
}
