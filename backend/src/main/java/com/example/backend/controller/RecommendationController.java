package com.example.backend.controller;

import com.example.backend.model.Media;
import com.example.backend.service.RecommendationService;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/api/recommendations")
public class RecommendationController {

    private final RecommendationService recommendationService;

    public RecommendationController(RecommendationService recommendationService) {
        this.recommendationService = recommendationService;
    }

    @GetMapping
    public List<Media> getRecommendations(
        @RequestParam(name = "genres", required = false) List<String> genres,
        @RequestParam(name = "genresCsv", required = false) String genresCsv,
        @RequestParam(name = "years", required = false) List<Integer> years,
        @RequestParam(name = "yearsCsv", required = false) String yearsCsv,
        @RequestParam(name = "moods", required = false) List<String> moods,
        @RequestParam(name = "moodsCsv", required = false) String moodsCsv,
        @RequestParam(name = "minVotes", required = false) Integer minVotes,
        @RequestParam(name = "maxVotes", required = false) Integer maxVotes,
        @RequestParam(name = "page", defaultValue = "1") int page
    ) {
        List<String> mergedGenres = merge(genres, splitCsv(genresCsv));
        List<Integer> mergedYears = merge(years, splitCsvInt(yearsCsv));
        List<String> mergedMoods  = merge(moods, splitCsv(moodsCsv));

        return recommendationService.getRecommendations(
                mergedGenres, mergedYears, mergedMoods, minVotes, maxVotes, page
        );

        
    }

    private List<String> splitCsv(String csv) {
        if (csv == null || csv.isBlank()) return null;
        return Arrays.stream(csv.split(",")).map(String::trim).filter(s -> !s.isEmpty()).toList();
    }

    private List<Integer> splitCsvInt(String csv) {
        if (csv == null || csv.isBlank()) return null;
        return Arrays.stream(csv.split(",")).map(String::trim).filter(s -> !s.isEmpty())
                .map(Integer::parseInt).toList();
    }

    private <T> List<T> merge(List<T> a, List<T> b) {
        if ((a == null || a.isEmpty()) && (b == null || b.isEmpty())) return null;
        if (a == null || a.isEmpty()) return b;
        if (b == null || b.isEmpty()) return a;
        var out = new ArrayList<T>(a.size() + b.size());
        out.addAll(a); out.addAll(b);
        return out;
    }
}
