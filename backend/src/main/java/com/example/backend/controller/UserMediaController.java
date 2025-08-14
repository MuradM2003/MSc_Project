package com.example.backend.controller;

import com.example.backend.dto.LikeViewDTO;
import com.example.backend.dto.MediaBriefDTO;
import com.example.backend.dto.WatchlistItemDTO;
import com.example.backend.dto.WatchlistViewDTO;
import com.example.backend.service.UserMediaService;
import com.example.backend.service.UserMediaService.PreconditionFailedException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class UserMediaController {

    private final UserMediaService service;
    public UserMediaController(UserMediaService service) { this.service = service; }

    @PostMapping("/likes/{mediaId}")
    public ResponseEntity<Void> like(@PathVariable String mediaId) {
        service.like(mediaId);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/likes/{mediaId}")
    public ResponseEntity<Void> unlike(@PathVariable String mediaId) {
        service.unlike(mediaId);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/likes")
    public List<LikeViewDTO> likes() {
        return service.listLikesView();
    }


    @GetMapping("/watchlist")
    public ResponseEntity<List<WatchlistViewDTO>> getWatchlist() {

        var raw = service.listWatchlist();
        String etag = service.computeWatchlistETag(raw);

        var view = service.listWatchlistView();
        return ResponseEntity.ok()
                .header(HttpHeaders.ETAG, etag != null ? etag : "")
                .body(view);
    }

    @PostMapping("/watchlist/{mediaId}")
    public ResponseEntity<Void> addWatchlist(@PathVariable String mediaId) {
        String etag = service.addToWatchlist(mediaId);
        return ResponseEntity.ok().header(HttpHeaders.ETAG, etag != null ? etag : "").build();
    }

    @DeleteMapping("/watchlist/{mediaId}")
    public ResponseEntity<Void> removeWatchlist(@PathVariable String mediaId) {
        String etag = service.removeFromWatchlist(mediaId);
        return ResponseEntity.ok().header(HttpHeaders.ETAG, etag != null ? etag : "").build();
    }

    @PutMapping("/watchlist")
    public ResponseEntity<Void> reorderWatchlist(@RequestHeader(value = HttpHeaders.IF_MATCH, required = false) String ifMatch,
                                                 @RequestBody List<WatchlistItemDTO> order) {
        try {
            String etag = service.reorderWatchlist(ifMatch, order);
            return ResponseEntity.ok().header(HttpHeaders.ETAG, etag != null ? etag : "").build();
        } catch (PreconditionFailedException p) {
            return ResponseEntity.status(412)
                    .header(HttpHeaders.ETAG, p.currentETag != null ? p.currentETag : "")
                    .build();
        }
    }

    @GetMapping("/similar")
    public List<MediaBriefDTO> getSimilarTasteRecommendations() {
        return service.getSimilarTasteRecommendations();
    }
}
