package com.example.backend.spec;

import com.example.backend.model.Media;
import org.springframework.data.jpa.domain.Specification;
import jakarta.persistence.criteria.Predicate;

import java.util.List;

public class MediaSpecifications {


    public static Specification<Media> hasExactGenres(List<String> required) {
        return (root, query, cb) -> {
            Predicate[] containsAll = required.stream()
                    .map(g -> cb.isTrue(cb.function(
                            "JSON_CONTAINS", Boolean.class, root.get("genres"), cb.literal("\"" + g + "\"")
                    )))
                    .toArray(Predicate[]::new);

            Predicate lengthMatches = cb.equal(
                    cb.function("JSON_LENGTH", Integer.class, root.get("genres")),
                    required.size()
            );

            return cb.and(cb.and(containsAll), lengthMatches);
        };
    }


    public static Specification<Media> hasAnyYear(List<Integer> years) {
        return (root, query, cb) -> root.get("year").in(years);
    }


    public static Specification<Media> hasExactMoods(List<String> required) {
        return (root, query, cb) -> {
            Predicate[] containsAll = required.stream()
                    .map(m -> cb.isTrue(cb.function(
                            "JSON_CONTAINS", Boolean.class, root.get("predictedEmotions"), cb.literal("\"" + m + "\"")
                    )))
                    .toArray(Predicate[]::new);

            Predicate lengthMatches = cb.equal(
                    cb.function("JSON_LENGTH", Integer.class, root.get("predictedEmotions")),
                    required.size()
            );

            return cb.and(cb.and(containsAll), lengthMatches);
        };
    }

    public static Specification<Media> hasMinVotes(Integer minVotes) {
        return (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("numVotes"), minVotes);
    }

    public static Specification<Media> hasMaxVotes(Integer maxVotes) {
        return (root, query, cb) -> cb.lessThanOrEqualTo(root.get("numVotes"), maxVotes);
    }
}
