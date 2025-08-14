package com.example.backend.dto;

import java.time.Instant;

public record LikeViewDTO(
        MediaBriefDTO media,
        Instant likedAt
) {}
