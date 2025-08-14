package com.example.backend.controller;

import com.example.backend.dto.LikeViewDTO;
import com.example.backend.dto.MediaBriefDTO;
import com.example.backend.dto.WatchlistItemDTO;
import com.example.backend.dto.WatchlistViewDTO;
import com.example.backend.service.UserMediaService;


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
    public List<WatchlistViewDTO> getWatchlist() {
        return service.listWatchlistView();
    }

    @PostMapping("/watchlist/{mediaId}")
    public ResponseEntity<Void> addWatchlist(@PathVariable String mediaId) {
        service.addToWatchlist(mediaId);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/watchlist/{mediaId}")
    public ResponseEntity<Void> removeWatchlist(@PathVariable String mediaId) {
        service.removeFromWatchlist(mediaId);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/watchlist")
    public ResponseEntity<Void> reorderWatchlist(@RequestBody List<String> mediaIds) {
        try {
            System.out.println("🔄 Reorder request - received " + (mediaIds != null ? mediaIds.size() : 0) + " items");
            System.out.println("📝 Media IDs: " + (mediaIds != null ? mediaIds.subList(0, Math.min(3, mediaIds.size())) : "null"));
            
            service.reorderWatchlist(mediaIds);
            System.out.println("✅ Reorder completed successfully");
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            System.err.println("❌ Reorder failed: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).build();
        }
    }



    @GetMapping("/similar")
    public List<MediaBriefDTO> getSimilarTasteRecommendations() {
        return service.getSimilarTasteRecommendations();
    }
}
