package com.example.backend.dto;

import java.time.Instant;

public record WatchlistViewDTO(
        MediaBriefDTO media,
        Integer position,
        Instant addedAt
) {}
