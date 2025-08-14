package com.example.backend.repository;

import com.example.backend.model.Media;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;


public interface MediaRepository extends JpaRepository<Media, String>, JpaSpecificationExecutor<Media> {
    Page<Media> findByPrimaryTitleContainingIgnoreCase(String q, Pageable pageable);
}