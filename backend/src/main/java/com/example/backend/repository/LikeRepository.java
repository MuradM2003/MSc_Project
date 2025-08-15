package com.example.backend.repository;

import com.example.backend.model.Like;
import com.example.backend.model.LikeId;
import com.example.backend.model.Media;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface LikeRepository extends JpaRepository<Like, LikeId> {
    List<Like> findByIdUserId(Long userId);

    @Query("select l from Like l join fetch l.media where l.id.userId = :userId")
    List<Like> findWithMediaByUserId(@Param("userId") Long userId);

    @Query(value = """
        SELECT m.* 
        FROM media m
        JOIN likes l ON m.tconst = l.media_id
        WHERE l.user_id IN (
            SELECT DISTINCT l2.user_id
            FROM likes l1
            JOIN likes l2 ON l1.media_id = l2.media_id
            WHERE l1.user_id = :userId
              AND l2.user_id <> :userId
        )
        AND m.tconst NOT IN (
            SELECT media_id FROM likes WHERE user_id = :userId
        )
        ORDER BY m.numVotes DESC
        LIMIT 20000
    """, nativeQuery = true)
    List<Media> findSimilarTasteRecommendations(@Param("userId") Long userId);
}
