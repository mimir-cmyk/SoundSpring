package com.soundspring.soundspring.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.soundspring.soundspring.exception.BusinessException;
import org.springframework.http.HttpStatus;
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
    private static final Logger log = LoggerFactory.getLogger(MaintenanceService.class);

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
                        new BusinessException(HttpStatus.NOT_FOUND, "album.missing"));

        String imagePath = fileStorageService.storeImage(file);

        // Save the image URL in PostgreSQL
        album.setCoverImagePath(imagePath);
        albumRepository.save(album);
        AuditLog.committed(log, "Album cover uploaded albumId={}", albumId);
    }

    @Transactional
    public void uploadConcertPoster(Long concertId, MultipartFile file) {


        Concert concert = concertRepository.findById(concertId)
                .orElseThrow(() ->
                        new BusinessException(HttpStatus.NOT_FOUND, "concert.missing"));

        String imagePath = fileStorageService.storeImage(file);

        concert.setPosterImagePath(imagePath);
        concertRepository.save(concert);
        AuditLog.committed(log, "Concert poster uploaded concertId={}", concertId);
    }
}
