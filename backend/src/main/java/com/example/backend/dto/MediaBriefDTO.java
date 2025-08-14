package com.example.backend.dto;

import java.util.List;

public record MediaBriefDTO(
        String tconst,
        String titleType,
        String primaryTitle,
        Integer year,
        List<String> genres,
        Integer numVotes,
        String posterUrl,
        String plotSummary,
        List<String> emotions) {

}
