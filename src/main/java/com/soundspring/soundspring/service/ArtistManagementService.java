package com.soundspring.soundspring.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.soundspring.soundspring.exception.BusinessException;
import org.springframework.http.HttpStatus;
import com.soundspring.soundspring.dto.ArtistRequest;
import com.soundspring.soundspring.entity.Artist;
import com.soundspring.soundspring.repository.AlbumRepository;
import com.soundspring.soundspring.repository.ArtistRepository;
import com.soundspring.soundspring.repository.ConcertRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ArtistManagementService {
    private static final Logger log = LoggerFactory.getLogger(ArtistManagementService.class);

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
            throw new BusinessException(HttpStatus.CONFLICT, "artist.exists");
        }

        Artist artist = new Artist(
                name,
                request.biography().trim(),
                request.country().trim());

        var saved = artistRepository.save(artist);
        AuditLog.committed(log, "Artist created id={}", saved.getId());
        return toResponse(saved);
    }

    @Transactional
    public ArtistResponse updateArtist(
            Long id, ArtistRequest request) {

        Artist artist = artistRepository.findById(id)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "artist.missing"));

        String name = request.name().trim();

        artistRepository.findByNameIgnoreCase(name)
                .ifPresent(existing -> {
                    if (!existing.getId().equals(id)) {
                        throw new BusinessException(HttpStatus.CONFLICT, "artist.nameTaken");
                    }
                });

        artist.setName(name);
        artist.setBiography(request.biography().trim());
        artist.setCountry(request.country().trim());

        var saved = artistRepository.save(artist);
        AuditLog.committed(log, "Artist updated id={}", saved.getId());
        return toResponse(saved);
    }

    @Transactional
    public void deleteArtist(Long id) {

        Artist artist = artistRepository.findById(id)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "artist.missing"));

        if (albumRepository.existsByArtistId(id)
                || concertRepository.existsByArtistId(id)) {

            throw new BusinessException(HttpStatus.CONFLICT, "artist.inUse");
        }

        artistRepository.delete(artist);
        AuditLog.committed(log, "Artist deleted id={}", id);
    }

    private ArtistResponse toResponse(Artist artist) {
        return new ArtistResponse(
                artist.getId(),
                artist.getName(),
                artist.getBiography(),
                artist.getCountry());
    }
}
