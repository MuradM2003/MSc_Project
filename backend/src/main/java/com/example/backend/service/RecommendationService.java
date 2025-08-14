package com.example.backend.service;

import com.example.backend.model.Media;
import com.example.backend.repository.MediaRepository;
import com.example.backend.spec.MediaSpecifications;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class RecommendationService {

    private final MediaRepository mediaRepository;
    private static final int PAGE_SIZE = 10;
    private static final int SHUFFLE_POOL_SIZE = 25000;
    private static final int DEFAULT_MIN_VOTES = 1;

    public RecommendationService(MediaRepository mediaRepository) {
        this.mediaRepository = mediaRepository;
    }

    public List<Media> getRecommendations(
            List<String> genres,
            List<Integer> years,
            List<String> moods,
            Integer minVotes,
            Integer maxVotes,
            int page
    ) {
        Specification<Media> spec = (root, query, cb) -> cb.conjunction();

        int effectiveMinVotes = (minVotes != null) ? minVotes : DEFAULT_MIN_VOTES;
        spec = spec.and(MediaSpecifications.hasMinVotes(effectiveMinVotes));

        if (genres != null && !genres.isEmpty()) {
            spec = spec.and(MediaSpecifications.hasExactGenres(genres));
        }
        if (years != null && !years.isEmpty()) {
            spec = spec.and(MediaSpecifications.hasAnyYear(years));
        }
        if (moods != null && !moods.isEmpty()) {
            spec = spec.and(MediaSpecifications.hasExactMoods(moods));
        }
        if (maxVotes != null) {
            spec = spec.and(MediaSpecifications.hasMaxVotes(maxVotes));
        }

        var page0 = mediaRepository.findAll(
                spec, PageRequest.of(0, SHUFFLE_POOL_SIZE)
        ).getContent();
        System.out.println(page0.size() + " random items selected from database");

        List<Media> pool = new ArrayList<>(page0);
        Collections.shuffle(pool);

        int fromIndex = Math.max((page - 1) * PAGE_SIZE, 0);
        int toIndex = Math.min(fromIndex + PAGE_SIZE, pool.size());
        if (fromIndex >= pool.size()) return Collections.emptyList();
        var result = pool.subList(fromIndex, toIndex);
        System.out.println(result.size() + " items returned for page " + page);

        return result;
    }
}
