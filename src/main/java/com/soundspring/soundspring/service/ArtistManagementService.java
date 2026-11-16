package com.soundspring.soundspring.service;

import com.soundspring.soundspring.dto.ArtistRequest;
import com.soundspring.soundspring.entity.Artist;
import com.soundspring.soundspring.repository.AlbumRepository;
import com.soundspring.soundspring.repository.ArtistRepository;
import com.soundspring.soundspring.repository.ConcertRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ArtistManagementService {

    private final ArtistRepository artistRepository;
    private final AlbumRepository albumRepository;
    private final ConcertRepository concertRepository;

    public ArtistManagementService(
            ArtistRepository artistRepository,
            AlbumRepository albumRepository,
            ConcertRepository concertRepository) {

        this.artistRepository = artistRepository;
        this.albumRepository = albumRepository;
        this.concertRepository = concertRepository;
    }

    public record ArtistResponse(
            Long id,
            String name,
            String biography,
            String country
    ) {}

    @Transactional
    public ArtistResponse createArtist(ArtistRequest request) {

        String name = request.name().trim();

        if (artistRepository.findByNameIgnoreCase(name).isPresent()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Artist already exists");
        }

        Artist artist = new Artist(
                name,
                request.biography().trim(),
                request.country().trim());

        return toResponse(artistRepository.save(artist));
    }

    @Transactional
    public ArtistResponse updateArtist(
            Long id, ArtistRequest request) {

        Artist artist = artistRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Artist not found"));

        String name = request.name().trim();

        artistRepository.findByNameIgnoreCase(name)
                .ifPresent(existing -> {
                    if (!existing.getId().equals(id)) {
                        throw new ResponseStatusException(
                                HttpStatus.CONFLICT,
                                "Another artist already uses this name");
                    }
                });

        artist.setName(name);
        artist.setBiography(request.biography().trim());
        artist.setCountry(request.country().trim());

        return toResponse(artistRepository.save(artist));
    }

    @Transactional
    public void deleteArtist(Long id) {

        Artist artist = artistRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Artist not found"));

        if (albumRepository.existsByArtistId(id)
                || concertRepository.existsByArtistId(id)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot delete an artist with albums or concerts");
        }

        artistRepository.delete(artist);
    }

    private ArtistResponse toResponse(Artist artist) {
        return new ArtistResponse(
                artist.getId(),
                artist.getName(),
                artist.getBiography(),
                artist.getCountry());
    }
}
