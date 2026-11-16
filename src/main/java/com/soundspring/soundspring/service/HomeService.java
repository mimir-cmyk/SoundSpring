package com.soundspring.soundspring.service;

import com.soundspring.soundspring.entity.Album;
import com.soundspring.soundspring.entity.Concert;
import com.soundspring.soundspring.repository.AlbumRepository;
import com.soundspring.soundspring.repository.ConcertRepository;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class HomeService {

    private final AlbumRepository albumRepository;
    private final ConcertRepository concertRepository;

    public HomeService(
            AlbumRepository albumRepository,
            ConcertRepository concertRepository) {

        this.albumRepository = albumRepository;
        this.concertRepository = concertRepository;
    }

    @Transactional(readOnly = true)
    public List<Album> getFeaturedAlbums() {

        return albumRepository.findAll(
                PageRequest.of(
                        0, 4,
                        Sort.by("title").ascending()
                )
        ).getContent();
    }

    @Transactional(readOnly = true)
    public List<Concert> getUpcomingConcerts() {

        return concertRepository.findByConcertDateAfter(
                LocalDateTime.now(),
                PageRequest.of(
                        0, 3,
                        Sort.by("concertDate").ascending()
                )
        ).getContent();
    }
}
