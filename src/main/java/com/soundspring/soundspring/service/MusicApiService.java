package com.soundspring.soundspring.service;

import com.soundspring.soundspring.entity.*;
import com.soundspring.soundspring.repository.*;

import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class MusicApiService {

    private final ArtistRepository artistRepository;
    private final AlbumRepository albumRepository;
    private final ConcertRepository concertRepository;

    public MusicApiService(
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

    public record AlbumResponse(
            Long id,
            String title,
            Integer releaseYear,
            String coverImagePath,
            Long artistId,
            String artistName
    ) {}

    public record ConcertResponse(
            Long id,
            String title,
            String venue,
            String city,
            LocalDateTime concertDate,
            BigDecimal ticketPrice,
            int availableTickets,
            String posterImagePath,
            Long artistId,
            String artistName
    ) {}

    @Transactional(readOnly = true)
    public List<ArtistResponse> getArtists() {
        return artistRepository.findAll(
                        Sort.by("name"))
                .stream()
                .map(this::toArtistResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ArtistResponse getArtist(Long id) {
        Artist artist = artistRepository.findById(id)
                .orElseThrow(() ->
                        new org.springframework.web.server
                                .ResponseStatusException(
                                org.springframework.http.HttpStatus.NOT_FOUND,
                                "Artist not found"));

        return toArtistResponse(artist);
    }

    @Transactional(readOnly = true)
    public Page<AlbumResponse> getAlbums(Pageable pageable) {
        return albumRepository.findAll(pageable)
                .map(this::toAlbumResponse);
    }

    @Transactional(readOnly = true)
    public AlbumResponse getAlbum(Long id) {
        Album album = albumRepository.findById(id)
                .orElseThrow(() ->
                        new org.springframework.web.server
                                .ResponseStatusException(
                                org.springframework.http.HttpStatus.NOT_FOUND,
                                "Album not found"));

        return toAlbumResponse(album);
    }

    @Transactional(readOnly = true)
    public Page<ConcertResponse> getConcerts(Pageable pageable) {
        return concertRepository.findAll(pageable)
                .map(this::toConcertResponse);
    }

    @Transactional(readOnly = true)
    public ConcertResponse getConcert(Long id) {
        Concert concert = concertRepository.findById(id)
                .orElseThrow(() ->
                        new org.springframework.web.server
                                .ResponseStatusException(
                                org.springframework.http.HttpStatus.NOT_FOUND,
                                "Concert not found"));

        return toConcertResponse(concert);
    }

    private ArtistResponse toArtistResponse(Artist artist) {
        return new ArtistResponse(
                artist.getId(),
                artist.getName(),
                artist.getBiography(),
                artist.getCountry()
        );
    }

    private AlbumResponse toAlbumResponse(Album album) {
        return new AlbumResponse(
                album.getId(),
                album.getTitle(),
                album.getReleaseYear(),
                album.getCoverImagePath(),
                album.getArtist().getId(),
                album.getArtist().getName()
        );
    }

    private ConcertResponse toConcertResponse(Concert concert) {
        return new ConcertResponse(
                concert.getId(),
                concert.getTitle(),
                concert.getVenue(),
                concert.getCity(),
                concert.getConcertDate(),
                concert.getTicketPrice(),
                concert.getAvailableTickets(),
                concert.getPosterImagePath(),
                concert.getArtist().getId(),
                concert.getArtist().getName()
        );
    }
}
