package com.soundspring.soundspring.service;

import com.soundspring.soundspring.dto.AlbumRequest;
import com.soundspring.soundspring.entity.Album;
import com.soundspring.soundspring.entity.Artist;
import com.soundspring.soundspring.entity.Genre;
import com.soundspring.soundspring.exception.ResourceNotFoundException;
import com.soundspring.soundspring.repository.AlbumRepository;
import com.soundspring.soundspring.repository.ArtistRepository;
import com.soundspring.soundspring.repository.GenreRepository;
import com.soundspring.soundspring.service.MusicApiService.AlbumResponse;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class AlbumManagementService {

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
        return toResponse(albumRepository.save(album));
    }

    @Transactional
    public AlbumResponse updateAlbum(Long id, AlbumRequest request) {
        Album album = albumRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Album not found with id " + id));

        album.setTitle(request.title().trim());
        album.setReleaseYear(request.releaseYear());
        album.setArtist(findArtist(request.artistId()));
        album.setGenres(findGenres(request.genreIds()));

        return toResponse(albumRepository.save(album));
    }

    @Transactional
    public void deleteAlbum(Long id) {
        Album album = albumRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Album not found with id " + id));

        if (!album.getSongs().isEmpty() || !album.getReviews().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Cannot delete an album that has songs or reviews");
        }
        albumRepository.delete(album);
    }

    private Artist findArtist(Long artistId) {
        return artistRepository.findById(artistId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Artist not found with id " + artistId));
    }

    private Set<Genre> findGenres(Set<Long> genreIds) {
        Set<Genre> genres = new HashSet<>();
        if (genreIds == null || genreIds.isEmpty()) {
            return genres;
        }
        List<Genre> found = genreRepository.findAllById(genreIds);
        if (found.size() != genreIds.size()) {
            throw new ResourceNotFoundException("One or more genres were not found");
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