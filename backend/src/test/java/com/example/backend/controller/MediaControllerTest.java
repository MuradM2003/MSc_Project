package com.example.backend.controller;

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
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MediaControllerTest {

    @Mock
    private MediaRepository mediaRepository;

    private MediaController mediaController;

    @BeforeEach
    void setUp() {
        mediaController = new MediaController(mediaRepository);
    }

    @Test
    void testGetAllMedia() {
        // Given
        List<Media> mockMediaList = Arrays.asList(
                createMockMedia("tt0000001", "Test Movie 1"),
                createMockMedia("tt0000002", "Test Movie 2"),
                createMockMedia("tt0000003", "Test Movie 3")
        );
        
        when(mediaRepository.findAll()).thenReturn(mockMediaList);
        
        // When
        List<Media> result = mediaController.getAll();
        
        // Then
        assertNotNull(result);
        assertEquals(3, result.size());
        assertEquals("tt0000001", result.get(0).getTconst());
        assertEquals("Test Movie 1", result.get(0).getPrimaryTitle());
        assertEquals("tt0000002", result.get(1).getTconst());
        assertEquals("Test Movie 2", result.get(1).getPrimaryTitle());
        assertEquals("tt0000003", result.get(2).getTconst());
        assertEquals("Test Movie 3", result.get(2).getPrimaryTitle());
        
        verify(mediaRepository).findAll();
    }

    @Test
    void testGetAllMediaEmpty() {
        // Given
        when(mediaRepository.findAll()).thenReturn(Collections.emptyList());
        
        // When
        List<Media> result = mediaController.getAll();
        
        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        
        verify(mediaRepository).findAll();
    }

    @Test
    void testGetAllMediaWithRepositoryException() {
        // Given
        when(mediaRepository.findAll()).thenThrow(new RuntimeException("Database error"));
        
        // When & Then
        assertThrows(RuntimeException.class, () -> {
            mediaController.getAll();
        });
        
        verify(mediaRepository).findAll();
    }

    @Test
    void testSearchByTitleSuccess() {
        // Given
        String query = "test";
        int page = 1;
        int size = 20;
        
        List<Media> mockMediaList = Arrays.asList(
                createMockMedia("tt0000001", "Test Movie 1"),
                createMockMedia("tt0000002", "Test Movie 2")
        );
        
        Page<Media> mockPage = new PageImpl<>(mockMediaList);
        Pageable expectedPageable = PageRequest.of(0, size, Sort.by("primaryTitle").ascending());
        
        when(mediaRepository.findByPrimaryTitleContainingIgnoreCase(query.trim(), expectedPageable))
                .thenReturn(mockPage);
        
        // When
        List<Media> result = mediaController.searchByTitle(query, page, size);
        
        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("tt0000001", result.get(0).getTconst());
        assertEquals("Test Movie 2", result.get(1).getPrimaryTitle());
        
        verify(mediaRepository).findByPrimaryTitleContainingIgnoreCase(query.trim(), expectedPageable);
    }

    @Test
    void testSearchByTitleWithDifferentPage() {
        // Given
        String query = "action";
        int page = 2;
        int size = 10;
        
        List<Media> mockMediaList = Arrays.asList(
                createMockMedia("tt0000010", "Action Movie 10"),
                createMockMedia("tt0000011", "Action Movie 11")
        );
        
        Page<Media> mockPage = new PageImpl<>(mockMediaList);
        Pageable expectedPageable = PageRequest.of(1, size, Sort.by("primaryTitle").ascending());
        
        when(mediaRepository.findByPrimaryTitleContainingIgnoreCase(query.trim(), expectedPageable))
                .thenReturn(mockPage);
        
        // When
        List<Media> result = mediaController.searchByTitle(query, page, size);
        
        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        
        verify(mediaRepository).findByPrimaryTitleContainingIgnoreCase(query.trim(), expectedPageable);
    }

    @Test
    void testSearchByTitleWithLargePage() {
        // Given
        String query = "movie";
        int page = 1000;
        int size = 5;
        
        List<Media> mockMediaList = Collections.emptyList();
        Page<Media> mockPage = new PageImpl<>(mockMediaList);
        Pageable expectedPageable = PageRequest.of(999, size, Sort.by("primaryTitle").ascending());
        
        when(mediaRepository.findByPrimaryTitleContainingIgnoreCase(query.trim(), expectedPageable))
                .thenReturn(mockPage);
        
        // When
        List<Media> result = mediaController.searchByTitle(query, page, size);
        
        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        
        verify(mediaRepository).findByPrimaryTitleContainingIgnoreCase(query.trim(), expectedPageable);
    }

    @Test
    void testSearchByTitleWithZeroPage() {
        // Given
        String query = "movie";
        int page = 0;
        int size = 20;
        
        List<Media> mockMediaList = Arrays.asList(
                createMockMedia("tt0000001", "Movie 1")
        );
        
        Page<Media> mockPage = new PageImpl<>(mockMediaList);
        Pageable expectedPageable = PageRequest.of(0, size, Sort.by("primaryTitle").ascending());
        
        when(mediaRepository.findByPrimaryTitleContainingIgnoreCase(query.trim(), expectedPageable))
                .thenReturn(mockPage);
        
        // When
        List<Media> result = mediaController.searchByTitle(query, page, size);
        
        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        
        verify(mediaRepository).findByPrimaryTitleContainingIgnoreCase(query.trim(), expectedPageable);
    }

    @Test
    void testSearchByTitleWithNegativePage() {
        // Given
        String query = "movie";
        int page = -5;
        int size = 20;
        
        List<Media> mockMediaList = Arrays.asList(
                createMockMedia("tt0000001", "Movie 1")
        );
        
        Page<Media> mockPage = new PageImpl<>(mockMediaList);
        Pageable expectedPageable = PageRequest.of(0, size, Sort.by("primaryTitle").ascending());
        
        when(mediaRepository.findByPrimaryTitleContainingIgnoreCase(query.trim(), expectedPageable))
                .thenReturn(mockPage);
        
        // When
        List<Media> result = mediaController.searchByTitle(query, page, size);
        
        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        
        verify(mediaRepository).findByPrimaryTitleContainingIgnoreCase(query.trim(), expectedPageable);
    }

    @Test
    void testSearchByTitleWithNullQuery() {
        // Given
        String query = null;
        int page = 1;
        int size = 20;
        
        // When & Then
        assertThrows(ResponseStatusException.class, () -> {
            mediaController.searchByTitle(query, page, size);
        });
        
        verify(mediaRepository, never()).findByPrimaryTitleContainingIgnoreCase(any(), any());
    }

    @Test
    void testSearchByTitleWithEmptyQuery() {
        // Given
        String query = "";
        int page = 1;
        int size = 20;
        
        // When & Then
        assertThrows(ResponseStatusException.class, () -> {
            mediaController.searchByTitle(query, page, size);
        });
        
        verify(mediaRepository, never()).findByPrimaryTitleContainingIgnoreCase(any(), any());
    }

    @Test
    void testSearchByTitleWithBlankQuery() {
        // Given
        String query = "   ";
        int page = 1;
        int size = 20;
        
        // When & Then
        assertThrows(ResponseStatusException.class, () -> {
            mediaController.searchByTitle(query, page, size);
        });
        
        verify(mediaRepository, never()).findByPrimaryTitleContainingIgnoreCase(any(), any());
    }

    @Test
    void testSearchByTitleWithSpecialCharacters() {
        // Given
        String query = "test@#$%^&*()";
        int page = 1;
        int size = 20;
        
        List<Media> mockMediaList = Arrays.asList(
                createMockMedia("tt0000001", "Test@#$%^&*() Movie")
        );
        
        Page<Media> mockPage = new PageImpl<>(mockMediaList);
        Pageable expectedPageable = PageRequest.of(0, size, Sort.by("primaryTitle").ascending());
        
        when(mediaRepository.findByPrimaryTitleContainingIgnoreCase(query.trim(), expectedPageable))
                .thenReturn(mockPage);
        
        // When
        List<Media> result = mediaController.searchByTitle(query, page, size);
        
        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        
        verify(mediaRepository).findByPrimaryTitleContainingIgnoreCase(query.trim(), expectedPageable);
    }

    @Test
    void testSearchByTitleWithDefaultParameters() {
        // Given
        String query = "movie";
        // Using default values: page = 1, size = 20
        
        List<Media> mockMediaList = Arrays.asList(
                createMockMedia("tt0000001", "Movie 1"),
                createMockMedia("tt0000002", "Movie 2")
        );
        
        Page<Media> mockPage = new PageImpl<>(mockMediaList);
        Pageable expectedPageable = PageRequest.of(0, 20, Sort.by("primaryTitle").ascending());
        
        when(mediaRepository.findByPrimaryTitleContainingIgnoreCase(query.trim(), expectedPageable))
                .thenReturn(mockPage);
        
        // When
        List<Media> result = mediaController.searchByTitle(query, 1, 20);
        
        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        
        verify(mediaRepository).findByPrimaryTitleContainingIgnoreCase(query.trim(), expectedPageable);
    }

    @Test
    void testSearchByTitleWithLargeSize() {
        // Given
        String query = "movie";
        int page = 1;
        int size = 1000;
        
        List<Media> mockMediaList = Collections.emptyList();
        Page<Media> mockPage = new PageImpl<>(mockMediaList);
        Pageable expectedPageable = PageRequest.of(0, size, Sort.by("primaryTitle").ascending());
        
        when(mediaRepository.findByPrimaryTitleContainingIgnoreCase(query.trim(), expectedPageable))
                .thenReturn(mockPage);
        
        // When
        List<Media> result = mediaController.searchByTitle(query, page, size);
        
        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        
        verify(mediaRepository).findByPrimaryTitleContainingIgnoreCase(query.trim(), expectedPageable);
    }

    @Test
    void testSearchByTitleWithZeroSize() {
        // Given
        String query = "movie";
        int page = 1;
        int size = 0;
        
        // When & Then
        // PageRequest.of() throws IllegalArgumentException for size <= 0
        assertThrows(IllegalArgumentException.class, () -> {
            mediaController.searchByTitle(query, page, size);
        });
    }

    @Test
    void testSearchByTitleWithNegativeSize() {
        // Given
        String query = "movie";
        int page = 1;
        int size = -10;
        
        // When & Then
        // PageRequest.of() throws IllegalArgumentException for size <= 0
        assertThrows(IllegalArgumentException.class, () -> {
            mediaController.searchByTitle(query, page, size);
        });
    }

    @Test
    void testConstructor() {
        // Given & When
        MediaController controller = new MediaController(mediaRepository);
        
        // Then
        assertNotNull(controller);
        // Verify the field was set correctly using reflection
        MediaRepository repo = (MediaRepository) getFieldValue(controller, "mediaRepository");
        assertEquals(mediaRepository, repo);
    }

    @Test
    void testSearchByTitleWithRepositoryException() {
        // Given
        String query = "movie";
        int page = 1;
        int size = 20;
        
        when(mediaRepository.findByPrimaryTitleContainingIgnoreCase(eq(query.trim()), any(Pageable.class)))
                .thenThrow(new RuntimeException("Database error"));
        
        // When & Then
        assertThrows(RuntimeException.class, () -> {
            mediaController.searchByTitle(query, page, size);
        });
        
        verify(mediaRepository).findByPrimaryTitleContainingIgnoreCase(eq(query.trim()), any(Pageable.class));
    }

    @Test
    void testSearchByTitleWithValidQuery() {
        // Given
        String query = "test";
        int page = 1;
        int size = 20;
        List<Media> expectedMedia = Arrays.asList(
                Media.builder().tconst("tt0000001").primaryTitle("Test Movie").build(),
                Media.builder().tconst("tt0000002").primaryTitle("Another Test").build()
        );

        when(mediaRepository.findByPrimaryTitleContainingIgnoreCase(eq(query), any(Pageable.class)))
                .thenReturn(new org.springframework.data.domain.PageImpl<>(expectedMedia));

        // When
        List<Media> result = mediaController.searchByTitle(query, page, size);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Test Movie", result.get(0).getPrimaryTitle());
        assertEquals("Another Test", result.get(1).getPrimaryTitle());
        verify(mediaRepository).findByPrimaryTitleContainingIgnoreCase(eq(query), any(Pageable.class));
    }

    // Helper method to create mock Media objects
    private Media createMockMedia(String tconst, String primaryTitle) {
        return Media.builder()
                .tconst(tconst)
                .primaryTitle(primaryTitle)
                .year(2020)
                .genres("[\"Action\", \"Drama\"]")
                .numVotes(1000)
                .predictedEmotions("[\"Happy\", \"Exciting\"]")
                .plotSummary("Test plot")
                .posterUrl("http://example.com/poster.jpg")
                .build();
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
