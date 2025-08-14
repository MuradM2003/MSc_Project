package com.example.backend.repository;

import com.example.backend.model.Watchlist;
import com.example.backend.model.WatchlistId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface WatchlistRepository extends JpaRepository<Watchlist, WatchlistId> {
    List<Watchlist> findByIdUserIdOrderByPositionAsc(Long userId);
    boolean existsByIdUserIdAndIdMediaId(Long userId, String mediaId);
    Integer countByIdUserId(Long userId);

    @Query("""
           select w from Watchlist w
           join fetch w.media
           where w.id.userId = :userId
           order by w.position asc
           """)
    List<Watchlist> findWithMediaByUserIdOrderByPositionAsc(Long userId);
}
