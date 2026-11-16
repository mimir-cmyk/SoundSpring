package com.soundspring.soundspring.service;

import com.soundspring.soundspring.entity.Artist;
import com.soundspring.soundspring.entity.Album;
import com.soundspring.soundspring.entity.Concert;

import com.soundspring.soundspring.repository.ArtistRepository;
import com.soundspring.soundspring.repository.AlbumRepository;
import com.soundspring.soundspring.repository.ConcertRepository;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Pageable;
import java.util.List;

@Service
public class ArtistService {

    private final ArtistRepository artistRepository;
    private final AlbumRepository albumRepository;
    private final ConcertRepository concertRepository;

    public ArtistService(
            ArtistRepository artistRepository,
            AlbumRepository albumRepository,
            ConcertRepository concertRepository) {

        this.artistRepository = artistRepository;
        this.albumRepository = albumRepository;
        this.concertRepository = concertRepository;
    }

    @Transactional(readOnly = true)
    public List<Artist> getAllArtists() {
        return artistRepository.findAll(Sort.by("name"));
    }

    @Transactional(readOnly = true)
    public Artist getArtistById(Long id) {
        return artistRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Artist not found: " + id));
    }


    @Transactional(readOnly = true)
    public List<Album> getArtistAlbums(Long artistId) {
        return albumRepository.findByArtistId(
                artistId,
                Pageable.unpaged()
        ).stream().toList();
    }

    @Transactional(readOnly = true)
    public List<Concert> getArtistConcerts(Long artistId) {
        return concertRepository.findByArtistId(
                        artistId,
                        Pageable.unpaged()
                ).stream()
                .filter(c -> c.getConcertDate()
                        .isAfter(java.time.LocalDateTime.now()))
                .sorted(java.util.Comparator.comparing(
                        Concert::getConcertDate))
                .toList();
    }
}
