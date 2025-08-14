package com.example.backend.service;

import com.example.backend.dto.WatchlistItemDTO;
import com.example.backend.model.*;
import com.example.backend.repository.*;
import com.example.backend.util.AuthUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import com.example.backend.dto.LikeViewDTO;
import com.example.backend.dto.MediaBriefDTO;
import com.example.backend.dto.WatchlistViewDTO;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class UserMediaService {

    private final ObjectMapper mapper = new ObjectMapper();
    private final UserRepository userRepository;
    private final MediaRepository mediaRepository;
    private final LikeRepository likeRepository;
    private final WatchlistRepository watchlistRepository;

    public UserMediaService(UserRepository userRepository, MediaRepository mediaRepository,
                            LikeRepository likeRepository, WatchlistRepository watchlistRepository) {
        this.userRepository = userRepository;
        this.mediaRepository = mediaRepository;
        this.likeRepository = likeRepository;
        this.watchlistRepository = watchlistRepository;
    }

    private Long currentUserIdOrThrow() {
        Long id = AuthUser.id();
        if (id == null) throw new RuntimeException("Unauthorized");
        return id;
    }


    @Transactional
    public void like(String mediaId) {
        Long userId = currentUserIdOrThrow();
        Media media = mediaRepository.findById(mediaId).orElseThrow();
        User user = userRepository.findById(userId).orElseThrow();

        LikeId id = new LikeId(userId, media.getTconst());
        if (likeRepository.existsById(id)) return;

        Like like = Like.builder().id(id).user(user).media(media).build();
        likeRepository.save(like);
    }

    @Transactional
    public void unlike(String mediaId) {
        Long userId = currentUserIdOrThrow();
        likeRepository.deleteById(new LikeId(userId, mediaId));
    }

    public List<Like> listLikes() {
        return likeRepository.findByIdUserId(currentUserIdOrThrow());
    }


    public List<Watchlist> listWatchlist() {
        Long userId = currentUserIdOrThrow();
        return watchlistRepository.findByIdUserIdOrderByPositionAsc(userId);
    }

    public String computeWatchlistETag(List<Watchlist> items) {
        try {
            String payload = items.stream()
                    .sorted(Comparator.comparingInt(Watchlist::getPosition))
                    .map(w -> w.getId().getMediaId() + ":" + w.getPosition())
                    .reduce((a,b) -> a + "|" + b).orElse("");
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(payload.getBytes(StandardCharsets.UTF_8));
            return "W/\"" + Base64.getUrlEncoder().withoutPadding().encodeToString(digest) + "\"";
        } catch (Exception e) {
            return null;
        }
    }

    @Transactional
    public String addToWatchlist(String mediaId) {
        Long userId = currentUserIdOrThrow();
        if (watchlistRepository.existsByIdUserIdAndIdMediaId(userId, mediaId)) {
            return computeWatchlistETag(listWatchlist());
        }
        Media media = mediaRepository.findById(mediaId).orElseThrow();
        User user = userRepository.findById(userId).orElseThrow();
        int nextPos = (watchlistRepository.countByIdUserId(userId) == null ? 0 : watchlistRepository.countByIdUserId(userId)) + 1;

        Watchlist w = Watchlist.builder()
                .id(new WatchlistId(userId, media.getTconst()))
                .user(user)
                .media(media)
                .position(nextPos)
                .build();
        watchlistRepository.save(w);
        return computeWatchlistETag(listWatchlist());
    }

    @Transactional
    public String removeFromWatchlist(String mediaId) {
        Long userId = currentUserIdOrThrow();
        watchlistRepository.deleteById(new WatchlistId(userId, mediaId));
        List<Watchlist> items = watchlistRepository.findByIdUserIdOrderByPositionAsc(userId);
        int pos = 1;
        for (Watchlist w : items) { w.setPosition(pos++); }
        watchlistRepository.saveAll(items);
        return computeWatchlistETag(items);
    }

    @Transactional
    public String reorderWatchlist(String ifMatch, List<WatchlistItemDTO> newOrder) {
        Long userId = currentUserIdOrThrow();

        List<Watchlist> current = watchlistRepository.findByIdUserIdOrderByPositionAsc(userId);
        String currentETag = computeWatchlistETag(current);
        if (ifMatch == null || !ifMatch.equals(currentETag)) {
            throw new PreconditionFailedException(currentETag);
        }

        if (newOrder == null || newOrder.isEmpty() || newOrder.size() != current.size()) {
            throw new IllegalArgumentException("Full ordered list required");
        }

        for (WatchlistItemDTO dto : newOrder) {
            current.stream()
                    .filter(w -> w.getId().getMediaId().equals(dto.mediaId()))
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("Unknown mediaId: " + dto.mediaId()))
                    .setPosition(dto.position());
        }

        current.sort(Comparator.comparingInt(Watchlist::getPosition));
        int expected = 1;
        for (Watchlist w : current) {
            w.setPosition(expected++);
        }
        watchlistRepository.saveAll(current);
        return computeWatchlistETag(current);
    }


    public List<MediaBriefDTO> getSimilarTasteRecommendations() {
        Long userId = currentUserIdOrThrow();

        List<Media> candidates = likeRepository.findSimilarTasteRecommendations(userId);

        Collections.shuffle(candidates);

        return candidates.stream()
                .limit(10)
                .map(this::toBrief)
                .toList();
    }



    private MediaBriefDTO toBrief(com.example.backend.model.Media m) {
        return new MediaBriefDTO(
                m.getTconst(),
                m.getTitleType(),
                m.getPrimaryTitle(),
                m.getYear(),
                parseJsonArray(m.getGenres()),
                m.getNumVotes(),
                m.getPosterUrl(),
                m.getPlotSummary(),
                parseJsonArray(m.getPredictedEmotions())
        );
    }

    private java.util.List<String> parseJsonArray(String json) {
        try {
            if (json == null || json.isBlank()) return java.util.List.of();
            return mapper.readValue(json, new TypeReference<java.util.List<String>>() {});
        } catch (Exception e) {
            return java.util.List.of(json);
        }
    }

    public java.util.List<LikeViewDTO> listLikesView() {
        Long userId = currentUserIdOrThrow();
        return likeRepository.findWithMediaByUserId(userId).stream()
                .map(l -> new LikeViewDTO(toBrief(l.getMedia()), l.getCreatedAt()))
                .toList();
    }

    public java.util.List<WatchlistViewDTO> listWatchlistView() {
        Long userId = currentUserIdOrThrow();
        return watchlistRepository.findWithMediaByUserIdOrderByPositionAsc(userId).stream()
                .map(w -> new WatchlistViewDTO(toBrief(w.getMedia()), w.getPosition(), w.getCreatedAt()))
                .toList();
    }

    public static class PreconditionFailedException extends RuntimeException {
        public final String currentETag;
        public PreconditionFailedException(String etag) { super("If-Match failed"); this.currentETag = etag; }
    }
}
