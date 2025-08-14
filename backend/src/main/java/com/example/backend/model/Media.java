package com.example.backend.model;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "Media")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Media {

    @Id
    @Column(name = "tconst", length = 20)
    private String tconst;

    @Column(name = "titleType", length = 50)
    private String titleType;

    @Column(name = "primaryTitle", length = 255)
    private String primaryTitle;

    @Column(name = "year")
    private Integer year;

    @Column(name = "genres", columnDefinition = "json")
    private String genres;

    @Column(name = "numVotes")
    private Integer numVotes;

    @Column(name = "plot_summary", columnDefinition = "text")
    private String plotSummary;

    @Column(name = "poster_url", length = 512)
    private String posterUrl;

    @Column(name = "predicted_emotions", columnDefinition = "json")
    private String predictedEmotions;
}
