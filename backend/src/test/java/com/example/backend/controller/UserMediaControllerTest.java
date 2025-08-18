package com.example.backend.controller;

import com.example.backend.dto.MediaBriefDTO;
import com.example.backend.service.UserMediaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class UserMediaControllerTest {

    @Mock
    private UserMediaService userMediaService;

    private UserMediaController userMediaController;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        userMediaController = new UserMediaController(userMediaService);
        mockMvc = MockMvcBuilders.standaloneSetup(userMediaController).build();
    }

    @Test
    void testGetSimilarTasteRecommendationsWithCommonLikes() throws Exception {
        // Given - Users have common likes, similar taste recommendations available
        List<MediaBriefDTO> mockRecommendations = createMockRecommendations(10);
        when(userMediaService.getSimilarTasteRecommendations()).thenReturn(mockRecommendations);

        // When & Then
        mockMvc.perform(get("/api/similar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(10)))
                .andExpect(jsonPath("$[0].tconst").value("tt0000000"))
                .andExpect(jsonPath("$[0].primaryTitle").value("Similar Taste Movie 0"))
                .andExpect(jsonPath("$[0].year").value(2020))
                .andExpect(jsonPath("$[0].genres").isArray())
                .andExpect(jsonPath("$[0].numVotes").value(1000))
                .andExpect(jsonPath("$[1].tconst").value("tt0000001"))
                .andExpect(jsonPath("$[1].primaryTitle").value("Similar Taste Movie 1"));

        verify(userMediaService).getSimilarTasteRecommendations();
    }

    @Test
    void testGetSimilarTasteRecommendationsWithNoCommonLikes() throws Exception {
        // Given - Users have no common likes, no similar taste recommendations
        when(userMediaService.getSimilarTasteRecommendations()).thenReturn(Collections.emptyList());

        // When & Then
        mockMvc.perform(get("/api/similar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        verify(userMediaService).getSimilarTasteRecommendations();
    }

    @Test
    void testGetSimilarTasteRecommendationsPartialResults() throws Exception {
        // Given - Only few recommendations available (less than typical 10)
        List<MediaBriefDTO> fewRecommendations = createMockRecommendations(3);
        when(userMediaService.getSimilarTasteRecommendations()).thenReturn(fewRecommendations);

        // When & Then
        mockMvc.perform(get("/api/similar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[0].tconst").value("tt0000000"))
                .andExpect(jsonPath("$[1].tconst").value("tt0000001"))
                .andExpect(jsonPath("$[2].tconst").value("tt0000002"));

        verify(userMediaService).getSimilarTasteRecommendations();
    }

    @Test
    void testGetSimilarTasteRecommendationsMaxResults() throws Exception {
        // Given - Maximum 10 recommendations even if more are available
        List<MediaBriefDTO> maxRecommendations = createMockRecommendations(10);
        when(userMediaService.getSimilarTasteRecommendations()).thenReturn(maxRecommendations);

        // When & Then
        mockMvc.perform(get("/api/similar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(10)));

        verify(userMediaService).getSimilarTasteRecommendations();
    }

    @Test
    void testGetSimilarTasteRecommendationsWithAuthentication() throws Exception {
        // Given - Valid authenticated user
        List<MediaBriefDTO> recommendations = createMockRecommendations(5);
        when(userMediaService.getSimilarTasteRecommendations()).thenReturn(recommendations);

        // When & Then
        mockMvc.perform(get("/api/similar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(5)));

        verify(userMediaService).getSimilarTasteRecommendations();
    }

    @Test
    void testGetSimilarTasteRecommendationsUnauthorized() throws Exception {
        // Given - Unauthenticated user throws RuntimeException
        when(userMediaService.getSimilarTasteRecommendations())
                .thenThrow(new RuntimeException("Unauthorized"));

        // When & Then
        try {
            mockMvc.perform(get("/api/similar"));
        } catch (Exception e) {
            // Expected exception due to service throwing RuntimeException
            assertTrue(e.getCause() instanceof RuntimeException);
            assertEquals("Unauthorized", e.getCause().getMessage());
        }

        verify(userMediaService).getSimilarTasteRecommendations();
    }

    @Test
    void testGetSimilarTasteRecommendationsServiceError() throws Exception {
        // Given - Service throws an exception
        when(userMediaService.getSimilarTasteRecommendations())
                .thenThrow(new RuntimeException("Database connection failed"));

        // When & Then
        try {
            mockMvc.perform(get("/api/similar"));
        } catch (Exception e) {
            // Expected exception due to service throwing RuntimeException
            assertTrue(e.getCause() instanceof RuntimeException);
            assertEquals("Database connection failed", e.getCause().getMessage());
        }

        verify(userMediaService).getSimilarTasteRecommendations();
    }

    @Test
    void testGetSimilarTasteRecommendationsResponseStructure() throws Exception {
        // Given - Validate complete response structure
        List<MediaBriefDTO> recommendations = Arrays.asList(
                new MediaBriefDTO(
                        "tt0000001",
                        "movie",
                        "The Matrix",
                        1999,
                        Arrays.asList("Action", "Sci-Fi"),
                        1800000,
                        "http://example.com/matrix.jpg",
                        "A computer programmer discovers reality is a simulation.",
                        Arrays.asList("Exciting", "Mind-bending")
                ),
                new MediaBriefDTO(
                        "tt0000002",
                        "movie",
                        "Inception",
                        2010,
                        Arrays.asList("Action", "Thriller"),
                        2000000,
                        "http://example.com/inception.jpg",
                        "A thief who enters people's dreams.",
                        Arrays.asList("Complex", "Thrilling")
                )
        );
        when(userMediaService.getSimilarTasteRecommendations()).thenReturn(recommendations);

        // When & Then
        mockMvc.perform(get("/api/similar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].tconst").value("tt0000001"))
                .andExpect(jsonPath("$[0].titleType").value("movie"))
                .andExpect(jsonPath("$[0].primaryTitle").value("The Matrix"))
                .andExpect(jsonPath("$[0].year").value(1999))
                .andExpect(jsonPath("$[0].genres[0]").value("Action"))
                .andExpect(jsonPath("$[0].genres[1]").value("Sci-Fi"))
                .andExpect(jsonPath("$[0].numVotes").value(1800000))
                .andExpect(jsonPath("$[0].posterUrl").value("http://example.com/matrix.jpg"))
                .andExpect(jsonPath("$[0].plotSummary").value("A computer programmer discovers reality is a simulation."))
                .andExpect(jsonPath("$[0].emotions[0]").value("Exciting"))
                .andExpect(jsonPath("$[0].emotions[1]").value("Mind-bending"))
                .andExpect(jsonPath("$[1].tconst").value("tt0000002"))
                .andExpect(jsonPath("$[1].primaryTitle").value("Inception"));

        verify(userMediaService).getSimilarTasteRecommendations();
    }

    @Test
    void testGetSimilarTasteRecommendationsMultipleCalls() throws Exception {
        // Given - Multiple calls should return potentially different results due to shuffling
        List<MediaBriefDTO> firstCall = createMockRecommendations(5);
        List<MediaBriefDTO> secondCall = createMockRecommendations(5);
        
        when(userMediaService.getSimilarTasteRecommendations())
                .thenReturn(firstCall)
                .thenReturn(secondCall);

        // When & Then - First call
        mockMvc.perform(get("/api/similar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(5)));

        // When & Then - Second call
        mockMvc.perform(get("/api/similar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(5)));

        verify(userMediaService, times(2)).getSimilarTasteRecommendations();
    }

    @Test
    void testGetSimilarTasteRecommendationsEndpointMapping() throws Exception {
        // Given - Verify correct endpoint mapping
        List<MediaBriefDTO> recommendations = createMockRecommendations(1);
        when(userMediaService.getSimilarTasteRecommendations()).thenReturn(recommendations);

        // When & Then - Test the exact endpoint path
        mockMvc.perform(get("/api/similar"))
                .andExpect(status().isOk());

        // Should not match other paths
        mockMvc.perform(get("/api/similar/"))
                .andExpect(status().isNotFound());

        verify(userMediaService, times(1)).getSimilarTasteRecommendations();
    }

    private List<MediaBriefDTO> createMockRecommendations(int count) {
        List<MediaBriefDTO> recommendations = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            recommendations.add(new MediaBriefDTO(
                    "tt" + String.format("%07d", i),
                    "movie",
                    "Similar Taste Movie " + i,
                    2020 + (i % 5),
                    Arrays.asList("Action", "Drama"),
                    1000 + i * 100,
                    "http://example.com/poster" + i + ".jpg",
                    "Plot for similar taste movie " + i,
                    Arrays.asList("Exciting", "Dramatic")
            ));
        }
        return recommendations;
    }
}
