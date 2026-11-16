package com.soundspring.soundspring.repository;

import com.soundspring.soundspring.entity.Concert;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.time.LocalDateTime;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import java.util.Optional;

@Repository
public interface ConcertRepository extends
        JpaRepository<Concert, Long>,
        JpaSpecificationExecutor<Concert>  {

    Page<Concert> findByCityIgnoreCase(
            String city, Pageable pageable);

    Page<Concert> findByArtistId(
            Long artistId, Pageable pageable);


    @Query("""
        SELECT c FROM Concert c
        WHERE (:artistId IS NULL OR c.artist.id = :artistId)
          AND (:city IS NULL OR
               LOWER(c.city) LIKE LOWER(CONCAT('%', :city, '%')))
          AND (:fromDate IS NULL OR c.concertDate >= :fromDate)
          AND (:toDate IS NULL OR c.concertDate <= :toDate)
        """)
    Page<Concert> searchConcerts(
            @Param("artistId") Long artistId,
            @Param("city") String city,
            @Param("fromDate") LocalDateTime fromDate,
            @Param("toDate") LocalDateTime toDate,
            Pageable pageable);


    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM Concert c WHERE c.id = :id")
    Optional<Concert> findByIdForUpdate(@Param("id") Long id);

    Page<Concert> findByConcertDateAfter(
            LocalDateTime date, Pageable pageable);

    boolean existsByArtistId(Long artistId);
}
