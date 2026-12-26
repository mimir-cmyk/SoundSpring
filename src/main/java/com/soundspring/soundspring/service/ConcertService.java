package com.soundspring.soundspring.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.time.LocalDateTime;
import com.soundspring.soundspring.exception.BusinessException;
import org.springframework.http.HttpStatus;
import com.soundspring.soundspring.entity.Artist;
import com.soundspring.soundspring.entity.Concert;
import com.soundspring.soundspring.repository.ArtistRepository;
import com.soundspring.soundspring.repository.ConcertRepository;

import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
public class ConcertService {
    private static final Logger log = LoggerFactory.getLogger(ConcertService.class);

    private final ConcertRepository concertRepository;
    private final ArtistRepository artistRepository;

    public ConcertService(
            ConcertRepository concertRepository,
            ArtistRepository artistRepository) {
        this.concertRepository = concertRepository;
        this.artistRepository = artistRepository;
    }

    @Transactional(readOnly = true)
    public Page<Concert> getAllConcerts(
            int page, int size, String sortBy, String direction) {

        return concertRepository.findAll(
                createPageable(page, size, sortBy, direction));
    }

    @Transactional(readOnly = true)
    public Page<Concert> searchConcerts(
            Long artistId,
            String city,
            LocalDate fromDate,
            LocalDate toDate,
            int page,
            int size,
            String sortBy,
            String direction) {

        Specification<Concert> spec = (root, query, cb) -> {

            List<Predicate> predicates = new ArrayList<>();

            // Only show upcoming concerts
            predicates.add(cb.greaterThan(
                    root.get("concertDate"),
                    LocalDateTime.now()));

            if (artistId != null) {
                predicates.add(cb.equal(
                        root.get("artist").get("id"), artistId));
            }

            if (city != null && !city.isBlank()) {
                predicates.add(cb.like(
                        cb.lower(root.get("city")),
                        "%" + city.trim().toLowerCase(Locale.ROOT) + "%"));
            }

            if (fromDate != null) {
                predicates.add(cb.greaterThanOrEqualTo(
                        root.get("concertDate"),
                        fromDate.atStartOfDay()));
            }

            if (toDate != null) {
                predicates.add(cb.lessThan(
                        root.get("concertDate"),
                        toDate.plusDays(1).atStartOfDay()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return concertRepository.findAll(
                spec,
                createPageable(page, size, sortBy, direction));
    }

    @Transactional(readOnly = true)
    public Concert getConcertById(Long id) {
        var found = concertRepository.findById(id)
                .orElseThrow(() ->
                        new BusinessException(HttpStatus.NOT_FOUND, "concert.missing"));
        log.info("Concert read id={}", found.getId());
        return found;
    }

    @Transactional(readOnly = true)
    public List<Artist> getAllArtists() {
        return artistRepository.findAll(Sort.by("name"));
    }

    private Pageable createPageable(
            int page, int size, String sortBy, String direction) {

        if (page < 0 || size < 1 || size > 100) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "request.pagination");
        }

        Set<String> allowed = Set.of(
                "concertDate", "ticketPrice",
                "city", "title", "id");

        if (!allowed.contains(sortBy)) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "request.sort");
        }

        Sort.Direction sortDirection =
                Sort.Direction.fromString(direction);

        return PageRequest.of(
                page, size, Sort.by(sortDirection, sortBy));
    }
}
