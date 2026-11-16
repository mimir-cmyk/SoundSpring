package com.soundspring.soundspring.repository;

import com.soundspring.soundspring.entity.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {

    Optional<Review> findByUserIdAndAlbumId(Long userId, Long albumId);

    boolean existsByUserIdAndAlbumId(Long userId, Long albumId);

    Page<Review> findByAlbumId(Long albumId, Pageable pageable);

    @Query("""
        SELECT AVG(r.rating)
        FROM Review r
        WHERE r.album.id = :albumId
        """)
    Double findAverageRatingByAlbumId(
            @Param("albumId") Long albumId);
}
