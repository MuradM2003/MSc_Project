package com.example.backend.controller;

import com.example.backend.model.Media;
import com.example.backend.service.RecommendationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class RecommendationControllerTest {

    @Mock
    private RecommendationService recommendationService;

    private RecommendationController recommendationController;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        recommendationController = new RecommendationController(recommendationService);
        mockMvc = MockMvcBuilders.standaloneSetup(recommendationController).build();
    }

    @Test
    void testGetRecommendationsWithGenreFilter() throws Exception {
        // Given
        List<Media> mockRecommendations = createMockMediaList(10);
        when(recommendationService.getRecommendations(
                eq(Arrays.asList("Action", "Drama")), isNull(), isNull(), isNull(), isNull(), eq(1)
        )).thenReturn(mockRecommendations);

        // When & Then
        mockMvc.perform(get("/api/recommendations")
                        .param("genresCsv", "Action,Drama")
                        .param("page", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(10)))
                .andExpect(jsonPath("$[0].tconst").value("tt0000000"))
                .andExpect(jsonPath("$[0].primaryTitle").value("Test Movie 0"));

        verify(recommendationService).getRecommendations(
                eq(Arrays.asList("Action", "Drama")), isNull(), isNull(), isNull(), isNull(), eq(1)
        );
    }

    @Test
    void testGetRecommendationsWithYearFilter() throws Exception {
        // Given
        List<Media> mockRecommendations = createMockMediaList(10);
        when(recommendationService.getRecommendations(
                isNull(), eq(Arrays.asList(2020, 2021)), isNull(), isNull(), isNull(), eq(1)
        )).thenReturn(mockRecommendations);

        // When & Then
        mockMvc.perform(get("/api/recommendations")
                        .param("yearsCsv", "2020,2021")
                        .param("page", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(10)));

        verify(recommendationService).getRecommendations(
                isNull(), eq(Arrays.asList(2020, 2021)), isNull(), isNull(), isNull(), eq(1)
        );
    }

    @Test
    void testGetRecommendationsWithPopularityFilter() throws Exception {
        // Given
        List<Media> mockRecommendations = createMockMediaList(10);
        when(recommendationService.getRecommendations(
                isNull(), isNull(), isNull(), eq(1000), eq(500000), eq(1)
        )).thenReturn(mockRecommendations);

        // When & Then
        mockMvc.perform(get("/api/recommendations")
                        .param("minVotes", "1000")
                        .param("maxVotes", "500000")
                        .param("page", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(10)));

        verify(recommendationService).getRecommendations(
                isNull(), isNull(), isNull(), eq(1000), eq(500000), eq(1)
        );
    }

    @Test
    void testGetRecommendationsWithMoodFilter() throws Exception {
        // Given
        List<Media> mockRecommendations = createMockMediaList(10);
        when(recommendationService.getRecommendations(
                isNull(), isNull(), eq(Arrays.asList("Happy", "Exciting")), isNull(), isNull(), eq(1)
        )).thenReturn(mockRecommendations);

        // When & Then
        mockMvc.perform(get("/api/recommendations")
                        .param("moodsCsv", "Happy,Exciting")
                        .param("page", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(10)));

        verify(recommendationService).getRecommendations(
                isNull(), isNull(), eq(Arrays.asList("Happy", "Exciting")), isNull(), isNull(), eq(1)
        );
    }

    @Test
    void testGetRecommendationsWithAllFilters() throws Exception {
        // Given
        List<Media> mockRecommendations = createMockMediaList(5);
        when(recommendationService.getRecommendations(
                eq(Arrays.asList("Action")), 
                eq(Arrays.asList(2020)), 
                eq(Arrays.asList("Exciting")), 
                eq(1000), 
                eq(500000), 
                eq(1)
        )).thenReturn(mockRecommendations);

        // When & Then
        mockMvc.perform(get("/api/recommendations")
                        .param("genresCsv", "Action")
                        .param("yearsCsv", "2020")
                        .param("moodsCsv", "Exciting")
                        .param("minVotes", "1000")
                        .param("maxVotes", "500000")
                        .param("page", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(5)));

        verify(recommendationService).getRecommendations(
                eq(Arrays.asList("Action")), 
                eq(Arrays.asList(2020)), 
                eq(Arrays.asList("Exciting")), 
                eq(1000), 
                eq(500000), 
                eq(1)
        );
    }

    @Test
    void testGetRecommendationsWithNoParameters() throws Exception {
        // Given
        List<Media> mockRecommendations = createMockMediaList(10);
        when(recommendationService.getRecommendations(
                isNull(), isNull(), isNull(), isNull(), isNull(), eq(1)
        )).thenReturn(mockRecommendations);

        // When & Then
        mockMvc.perform(get("/api/recommendations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(10)));

        verify(recommendationService).getRecommendations(
                isNull(), isNull(), isNull(), isNull(), isNull(), eq(1)
        );
    }

    @Test
    void testGetRecommendationsWithListParameters() throws Exception {
        // Given
        List<Media> mockRecommendations = createMockMediaList(10);
        when(recommendationService.getRecommendations(
                eq(Arrays.asList("Action", "Comedy")), 
                eq(Arrays.asList(2020, 2021)), 
                eq(Arrays.asList("Happy")), 
                isNull(), 
                isNull(), 
                eq(1)
        )).thenReturn(mockRecommendations);

        // When & Then
        mockMvc.perform(get("/api/recommendations")
                        .param("genres", "Action")
                        .param("genres", "Comedy")
                        .param("years", "2020")
                        .param("years", "2021")
                        .param("moods", "Happy")
                        .param("page", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(10)));

        verify(recommendationService).getRecommendations(
                eq(Arrays.asList("Action", "Comedy")), 
                eq(Arrays.asList(2020, 2021)), 
                eq(Arrays.asList("Happy")), 
                isNull(), 
                isNull(), 
                eq(1)
        );
    }

    @Test
    void testGetRecommendationsWithMixedParameters() throws Exception {
        // Given
        List<Media> mockRecommendations = createMockMediaList(10);
        when(recommendationService.getRecommendations(
                eq(Arrays.asList("Action", "Drama", "Comedy")), 
                eq(Arrays.asList(2020, 2021, 2022)), 
                isNull(), 
                isNull(), 
                isNull(), 
                eq(1)
        )).thenReturn(mockRecommendations);

        // When & Then - Mix list params and CSV params (should merge)
        mockMvc.perform(get("/api/recommendations")
                        .param("genres", "Action")
                        .param("genresCsv", "Drama,Comedy")
                        .param("years", "2020")
                        .param("yearsCsv", "2021,2022")
                        .param("page", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(10)));

        verify(recommendationService).getRecommendations(
                eq(Arrays.asList("Action", "Drama", "Comedy")), 
                eq(Arrays.asList(2020, 2021, 2022)), 
                isNull(), 
                isNull(), 
                isNull(), 
                eq(1)
        );
    }

    @Test
    void testGetRecommendationsWithDifferentPages() throws Exception {
        // Given
        List<Media> mockRecommendationsPage1 = createMockMediaList(10);
        List<Media> mockRecommendationsPage2 = createMockMediaListWithOffset(10, 10);
        
        when(recommendationService.getRecommendations(
                isNull(), isNull(), isNull(), isNull(), isNull(), eq(1)
        )).thenReturn(mockRecommendationsPage1);
        
        when(recommendationService.getRecommendations(
                isNull(), isNull(), isNull(), isNull(), isNull(), eq(2)
        )).thenReturn(mockRecommendationsPage2);

        // When & Then - Page 1
        mockMvc.perform(get("/api/recommendations")
                        .param("page", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(10)))
                .andExpect(jsonPath("$[0].tconst").value("tt0000000"));

        // When & Then - Page 2
        mockMvc.perform(get("/api/recommendations")
                        .param("page", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(10)))
                .andExpect(jsonPath("$[0].tconst").value("tt0000010"));

        verify(recommendationService).getRecommendations(
                isNull(), isNull(), isNull(), isNull(), isNull(), eq(1)
        );
        verify(recommendationService).getRecommendations(
                isNull(), isNull(), isNull(), isNull(), isNull(), eq(2)
        );
    }

    @Test
    void testGetRecommendationsWithEmptyResult() throws Exception {
        // Given
        when(recommendationService.getRecommendations(
                eq(Arrays.asList("NonExistentGenre")), isNull(), isNull(), isNull(), isNull(), eq(1)
        )).thenReturn(new ArrayList<>());

        // When & Then
        mockMvc.perform(get("/api/recommendations")
                        .param("genresCsv", "NonExistentGenre")
                        .param("page", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        verify(recommendationService).getRecommendations(
                eq(Arrays.asList("NonExistentGenre")), isNull(), isNull(), isNull(), isNull(), eq(1)
        );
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
