package com.soundspring.soundspring.repository;

import com.soundspring.soundspring.entity.Album;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface AlbumRepository extends
        JpaRepository<Album, Long>,
        JpaSpecificationExecutor<Album> {

    Page<Album> findByTitleContainingIgnoreCase(
            String title, Pageable pageable);

    Page<Album> findByArtistId(
            Long artistId, Pageable pageable);

    @Query("""
        SELECT DISTINCT a FROM Album a
        LEFT JOIN a.genres g
        WHERE (:title IS NULL OR
               LOWER(a.title) LIKE LOWER(CONCAT('%', :title, '%')))
          AND (:artistId IS NULL OR a.artist.id = :artistId)
          AND (:genreId IS NULL OR g.id = :genreId)
          AND (:year IS NULL OR a.releaseYear = :year)
        """)
    Page<Album> searchAlbums(
            @Param("title") String title,
            @Param("artistId") Long artistId,
            @Param("genreId") Long genreId,
            @Param("year") Integer year,
            Pageable pageable);

    boolean existsByArtistId(Long artistId);
}
