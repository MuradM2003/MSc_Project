package com.example.backend.model;

import jakarta.persistence.Embeddable;
import lombok.*;

import java.io.Serializable;

@Embeddable
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class WatchlistId implements Serializable {
    private Long userId;
    private String mediaId;
}
