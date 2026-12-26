package com.soundspring.soundspring.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.Locale;
import java.util.ArrayList;
import com.soundspring.soundspring.exception.BusinessException;
import org.springframework.http.HttpStatus;
import com.soundspring.soundspring.entity.*;
import com.soundspring.soundspring.repository.*;

import jakarta.persistence.criteria.JoinType;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.soundspring.soundspring.entity.Song;

import java.util.List;
import java.util.Set;

@Service
public class AlbumService {
    private static final Logger log = LoggerFactory.getLogger(AlbumService.class);

    private final AlbumRepository albumRepository;
    private final ArtistRepository artistRepository;
    private final GenreRepository genreRepository;
    private final SongRepository songRepository;

    public AlbumService(
            AlbumRepository albumRepository,
            ArtistRepository artistRepository,
            GenreRepository genreRepository,
            SongRepository songRepository) {

        this.albumRepository = albumRepository;
        this.artistRepository = artistRepository;
        this.genreRepository = genreRepository;
        this.songRepository = songRepository;
    }
    @Transactional(readOnly = true)
    public List<Song> getAlbumSongs(Long albumId) {
        return songRepository.findByAlbumIdOrderByTrackNumberAsc(albumId);
    }

    @Transactional(readOnly = true)
    public Page<Album> getAllAlbums(
            int page, int size, String sortBy, String direction) {

        return albumRepository.findAll(
                createPageable(page, size, sortBy, direction));
    }

    @Transactional(readOnly = true)
    public Page<Album> searchAlbums(
            String title,
            Long artistId,
            Long genreId,
            Integer year,
            int page,
            int size,
            String sortBy,
            String direction) {

        Specification<Album> spec = (root, query, cb) -> {
            var predicates = new ArrayList<
                    jakarta.persistence.criteria.Predicate>();

            if (title != null && !title.isBlank()) {
                predicates.add(cb.like(
                        cb.lower(root.get("title")),
                        "%" + title.trim().toLowerCase(
                                Locale.ROOT) + "%"));
            }

            if (artistId != null) {
                predicates.add(cb.equal(
                        root.get("artist").get("id"), artistId));
            }

            if (genreId != null) {
                predicates.add(cb.equal(
                        root.join("genres", JoinType.INNER)
                                .get("id"), genreId));
            }

            if (year != null) {
                predicates.add(cb.equal(
                        root.get("releaseYear"), year));
            }

            return cb.and(predicates.toArray(
                    new jakarta.persistence.criteria.Predicate[0]));
        };

        return albumRepository.findAll(
                spec,
                createPageable(page, size, sortBy, direction));
    }

    @Transactional(readOnly = true)
    public Album getAlbumById(Long id) {
        var found = albumRepository.findById(id)
                .orElseThrow(() ->
                        new BusinessException(HttpStatus.NOT_FOUND, "album.missing"));
        log.info("Album read id={}", found.getId());
        return found;
    }

    @Transactional(readOnly = true)
    public List<Artist> getAllArtists() {
        return artistRepository.findAll(Sort.by("name"));
    }

    @Transactional(readOnly = true)
    public List<Genre> getAllGenres() {
        return genreRepository.findAll(Sort.by("name"));
    }

    private Pageable createPageable(
            int page, int size, String sortBy, String direction) {

        if (page < 0 || size < 1 || size > 100) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "request.pagination");
        }

        Set<String> allowedFields =
                Set.of("title", "releaseYear", "id");

        if (!allowedFields.contains(sortBy)) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "request.sort");
        }

        Sort.Direction sortDirection =
                Sort.Direction.fromString(direction);

        return PageRequest.of(
                page, size, Sort.by(sortDirection, sortBy));
    }
}
