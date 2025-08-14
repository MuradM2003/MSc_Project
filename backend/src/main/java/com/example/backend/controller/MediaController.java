package com.example.backend.controller;

import com.example.backend.model.Media;
import com.example.backend.repository.MediaRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/media")
public class MediaController {

    private final MediaRepository mediaRepository;

    public MediaController(MediaRepository mediaRepository) {
        this.mediaRepository = mediaRepository;
    }

    @GetMapping
    public List<Media> getAll() {
        return mediaRepository.findAll();
    }
    @GetMapping("/search")
    public List<Media> searchByTitle(
            @RequestParam("q") String q,
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "size", defaultValue = "20") int size
    ) {
        if (q == null || q.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Query param 'q' is required");
        }
        Pageable pageable = PageRequest.of(Math.max(page - 1, 0), size, Sort.by("primaryTitle").ascending());
        return mediaRepository.findByPrimaryTitleContainingIgnoreCase(q.trim(), pageable).getContent();
    }
}