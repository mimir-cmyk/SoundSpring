package com.soundspring.soundspring.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.Comparator;
import java.time.LocalDateTime;
import com.soundspring.soundspring.exception.BusinessException;
import org.springframework.http.HttpStatus;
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
    private static final Logger log = LoggerFactory.getLogger(ArtistService.class);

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
        var found = artistRepository.findById(id)
                .orElseThrow(() ->
                        new BusinessException(HttpStatus.NOT_FOUND, "artist.missing"));
        log.info("Artist read id={}", found.getId());
        return found;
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
                        .isAfter(LocalDateTime.now()))
                .sorted(Comparator.comparing(
                        Concert::getConcertDate))
                .toList();
    }
}
