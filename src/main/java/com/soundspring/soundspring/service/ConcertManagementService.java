package com.soundspring.soundspring.service;

import com.soundspring.soundspring.dto.ConcertRequest;
import com.soundspring.soundspring.entity.Artist;
import com.soundspring.soundspring.entity.Concert;
import com.soundspring.soundspring.exception.ResourceNotFoundException;
import com.soundspring.soundspring.repository.ArtistRepository;
import com.soundspring.soundspring.repository.ConcertRepository;
import com.soundspring.soundspring.service.MusicApiService.ConcertResponse;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ConcertManagementService {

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

        return toResponse(concertRepository.save(concert));
    }

    @Transactional
    public ConcertResponse updateConcert(Long id, ConcertRequest request) {
        Concert concert = concertRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Concert not found with id " + id));

        concert.updateDetails(
                request.title().trim(),
                request.venue().trim(),
                request.city().trim(),
                request.concertDate(),
                request.ticketPrice(),
                request.totalCapacity(),
                findArtist(request.artistId()));

        return toResponse(concertRepository.save(concert));
    }

    @Transactional
    public void deleteConcert(Long id) {
        Concert concert = concertRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Concert not found with id " + id));

        if (!concert.getBookings().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Cannot delete a concert that has bookings");
        }
        concertRepository.delete(concert);
    }

    private Artist findArtist(Long artistId) {
        return artistRepository.findById(artistId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Artist not found with id " + artistId));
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