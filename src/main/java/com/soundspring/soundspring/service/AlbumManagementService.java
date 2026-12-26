package com.soundspring.soundspring.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.soundspring.soundspring.exception.BusinessException;
import org.springframework.http.HttpStatus;
import com.soundspring.soundspring.dto.AlbumRequest;
import com.soundspring.soundspring.entity.Album;
import com.soundspring.soundspring.entity.Artist;
import com.soundspring.soundspring.entity.Genre;
import com.soundspring.soundspring.repository.AlbumRepository;
import com.soundspring.soundspring.repository.ArtistRepository;
import com.soundspring.soundspring.repository.GenreRepository;
import com.soundspring.soundspring.service.MusicApiService.AlbumResponse;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class AlbumManagementService {
    private static final Logger log = LoggerFactory.getLogger(AlbumManagementService.class);

    private final AlbumRepository albumRepository;
    private final ArtistRepository artistRepository;
    private final GenreRepository genreRepository;

    public AlbumManagementService(
            AlbumRepository albumRepository,
            ArtistRepository artistRepository,
            GenreRepository genreRepository) {
        this.albumRepository = albumRepository;
        this.artistRepository = artistRepository;
        this.genreRepository = genreRepository;
    }

    @Transactional
    public AlbumResponse createAlbum(AlbumRequest request) {
        Album album = new Album(
                request.title().trim(),
                request.releaseYear(),
                findArtist(request.artistId()));
        album.setGenres(findGenres(request.genreIds()));
        var saved = albumRepository.save(album);
        AuditLog.committed(log, "Album created id={}", saved.getId());
        return toResponse(saved);
    }

    @Transactional
    public AlbumResponse updateAlbum(Long id, AlbumRequest request) {
        Album album = albumRepository.findById(id)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "album.missing"));

        album.setTitle(request.title().trim());
        album.setReleaseYear(request.releaseYear());
        album.setArtist(findArtist(request.artistId()));
        album.setGenres(findGenres(request.genreIds()));

        var saved = albumRepository.save(album);
        AuditLog.committed(log, "Album updated id={}", saved.getId());
        return toResponse(saved);
    }

    @Transactional
    public void deleteAlbum(Long id) {
        Album album = albumRepository.findById(id)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "album.missing"));

        if (!album.getSongs().isEmpty() || !album.getReviews().isEmpty()) {
            throw new BusinessException(HttpStatus.CONFLICT, "album.inUse");
        }
        albumRepository.delete(album);
        AuditLog.committed(log, "Album deleted id={}", id);
    }

    private Artist findArtist(Long artistId) {
        return artistRepository.findById(artistId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "artist.missing"));
    }

    private Set<Genre> findGenres(Set<Long> genreIds) {
        Set<Genre> genres = new HashSet<>();
        if (genreIds == null || genreIds.isEmpty()) {
            return genres;
        }
        List<Genre> found = genreRepository.findAllById(genreIds);
        if (found.size() != genreIds.size()) {
            throw new BusinessException(HttpStatus.NOT_FOUND, "genres.missing");
        }
        genres.addAll(found);
        return genres;
    }

    private AlbumResponse toResponse(Album album) {
        return new AlbumResponse(
                album.getId(),
                album.getTitle(),
                album.getReleaseYear(),
                album.getCoverImagePath(),
                album.getArtist().getId(),
                album.getArtist().getName());

    }
}
