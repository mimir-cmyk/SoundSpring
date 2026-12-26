package com.soundspring.soundspring.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.soundspring.soundspring.entity.*;
import com.soundspring.soundspring.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;

@Service
public class SampleDataService {
    private static final Logger log = LoggerFactory.getLogger(SampleDataService.class);

    private final AlbumRepository albumRepository;

    public SampleDataService(AlbumRepository albumRepository) {
        this.albumRepository = albumRepository;
    }

    @Transactional
    public Album getOrCreateAlbum(
            String title, int year, Artist artist, Genre... genres) {

        Album album = albumRepository.findAll().stream()
                .filter(a -> a.getTitle().equalsIgnoreCase(title)
                        && a.getArtist().getId().equals(artist.getId()))
                .findFirst()
                .orElse(null);

        if (album == null) {
            album = new Album(title, year, artist);
        }

        album.getGenres().addAll(Arrays.asList(genres));

        var saved = albumRepository.save(album);
        AuditLog.committed(log, "Sample album saved id={}", saved.getId());
        return saved;
    }
}
