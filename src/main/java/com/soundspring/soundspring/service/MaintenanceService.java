package com.soundspring.soundspring.service;

import com.soundspring.soundspring.entity.Album;
import com.soundspring.soundspring.entity.Concert;
import com.soundspring.soundspring.repository.AlbumRepository;
import com.soundspring.soundspring.repository.ConcertRepository;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
public class MaintenanceService {

    private final AlbumRepository albumRepository;
    private final ConcertRepository concertRepository;
    private final FileStorageService fileStorageService;

    public MaintenanceService(
            AlbumRepository albumRepository,
            ConcertRepository concertRepository,
            FileStorageService fileStorageService) {

        this.albumRepository = albumRepository;
        this.concertRepository = concertRepository;
        this.fileStorageService = fileStorageService;
    }

    @Transactional(readOnly = true)
    public List<Album> getAlbums() {
        return albumRepository.findAll(Sort.by("title"));
    }

    @Transactional(readOnly = true)
    public List<Concert> getConcerts() {
        return concertRepository.findAll(Sort.by("title"));
    }

    @Transactional
    public void uploadAlbumCover(Long albumId, MultipartFile file) {

        // Verify the album exists before saving the image
        Album album = albumRepository.findById(albumId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Album not found."));

        String imagePath = fileStorageService.storeImage(file);

        // Save the image URL in PostgreSQL
        album.setCoverImagePath(imagePath);
        albumRepository.save(album);
    }

    @Transactional
    public void uploadConcertPoster(Long concertId, MultipartFile file) {


        Concert concert = concertRepository.findById(concertId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Concert not found."));

        String imagePath = fileStorageService.storeImage(file);

        concert.setPosterImagePath(imagePath);
        concertRepository.save(concert);
    }
}
