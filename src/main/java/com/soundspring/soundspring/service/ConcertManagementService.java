package com.soundspring.soundspring.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.soundspring.soundspring.exception.BusinessException;
import org.springframework.http.HttpStatus;
import com.soundspring.soundspring.dto.ConcertRequest;
import com.soundspring.soundspring.entity.Artist;
import com.soundspring.soundspring.entity.Concert;
import com.soundspring.soundspring.repository.ArtistRepository;
import com.soundspring.soundspring.repository.ConcertRepository;
import com.soundspring.soundspring.service.MusicApiService.ConcertResponse;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ConcertManagementService {
    private static final Logger log = LoggerFactory.getLogger(ConcertManagementService.class);

    private final ConcertRepository concertRepository;
    private final ArtistRepository artistRepository;

    public ConcertManagementService(
            ConcertRepository concertRepository,
            ArtistRepository artistRepository) {
        this.concertRepository = concertRepository;
        this.artistRepository = artistRepository;
    }

    @Transactional
    public ConcertResponse createConcert(ConcertRequest request) {
        Concert concert = new Concert(
                request.title().trim(),
                request.venue().trim(),
                request.city().trim(),
                request.concertDate(),
                request.ticketPrice(),
                request.totalCapacity(),
                findArtist(request.artistId()));

        var saved = concertRepository.save(concert);
        AuditLog.committed(log, "Concert created id={}", saved.getId());
        return toResponse(saved);
    }

    @Transactional
    public ConcertResponse updateConcert(Long id, ConcertRequest request) {
        Concert concert = concertRepository.findById(id)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "concert.missing"));

        concert.updateDetails(
                request.title().trim(),
                request.venue().trim(),
                request.city().trim(),
                request.concertDate(),
                request.ticketPrice(),
                request.totalCapacity(),
                findArtist(request.artistId()));

        var saved = concertRepository.save(concert);
        AuditLog.committed(log, "Concert updated id={}", saved.getId());
        return toResponse(saved);
    }

    @Transactional
    public void deleteConcert(Long id) {
        Concert concert = concertRepository.findById(id)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "concert.missing"));

        if (!concert.getBookings().isEmpty()) {
            throw new BusinessException(HttpStatus.CONFLICT, "concert.inUse");
        }
        concertRepository.delete(concert);
        AuditLog.committed(log, "Concert deleted id={}", id);
    }

    private Artist findArtist(Long artistId) {
        return artistRepository.findById(artistId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "artist.missing"));
    }

    private ConcertResponse toResponse(Concert concert) {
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
                concert.getArtist().getName());
    }
}
