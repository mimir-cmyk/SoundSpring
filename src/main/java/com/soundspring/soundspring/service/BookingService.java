package com.soundspring.soundspring.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.soundspring.soundspring.exception.BusinessException;
import org.springframework.http.HttpStatus;
import com.soundspring.soundspring.entity.*;
import com.soundspring.soundspring.repository.*;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class BookingService {
    private static final Logger log = LoggerFactory.getLogger(BookingService.class);

    private final BookingRepository bookingRepository;
    private final ConcertRepository concertRepository;
    private final UserRepository userRepository;

    public BookingService(
            BookingRepository bookingRepository,
            ConcertRepository concertRepository,
            UserRepository userRepository) {

        this.bookingRepository = bookingRepository;
        this.concertRepository = concertRepository;
        this.userRepository = userRepository;
    }


    @Transactional
    public Booking reserveTickets(
            Long userId, Long concertId, int quantity) {

        if (quantity < 1 || quantity > 20) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "booking.quantity");
        }

        // Lock concert to prevent simultaneous overbooking
        Concert concert = concertRepository
                .findByIdForUpdate(concertId)
                .orElseThrow(() ->
                        new BusinessException(HttpStatus.NOT_FOUND, "concert.missing"));

        // Prevent reservations for past concerts
        if (!concert.getConcertDate()
                .isAfter(LocalDateTime.now())) {

            throw new BusinessException(HttpStatus.CONFLICT, "booking.past");
        }

        if (concert.getAvailableTickets() < quantity) {
            throw new BusinessException(HttpStatus.CONFLICT, "booking.soldOut");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new BusinessException(HttpStatus.NOT_FOUND, "user.missing"));

        // Decrease available tickets
        concert.reserveTickets(quantity);

        // Calculate total price through Booking constructor
        Booking booking = new Booking(quantity, user, concert);

        // Save both changes in one transaction
        concertRepository.save(concert);

        var saved = bookingRepository.save(booking);
        AuditLog.committed(log, "Booking created id={}, concertId={} quantity={}", saved.getId(), saved.getConcert().getId(), saved.getQuantity());
        return saved;
    }


    @Transactional
    public Booking cancelBooking(Long bookingId, Long userId) {

        Booking booking = bookingRepository.findByIdForUpdate(bookingId)
                .orElseThrow(() ->
                        new BusinessException(HttpStatus.NOT_FOUND, "booking.missing"));

        // A user can only cancel their own booking
        if (!booking.getUser().getId().equals(userId)) {
            throw new BusinessException(HttpStatus.FORBIDDEN, "request.forbidden");
        }

        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new BusinessException(HttpStatus.CONFLICT, "booking.cancelled");
        }

        // Lock concert before modifying availability
        Concert concert = concertRepository
                .findByIdForUpdate(booking.getConcert().getId())
                .orElseThrow(() ->
                        new BusinessException(HttpStatus.NOT_FOUND, "concert.missing"));

        if (!concert.getConcertDate()
                .isAfter(LocalDateTime.now())) {
            throw new BusinessException(HttpStatus.CONFLICT, "booking.cancelPast");
        }

        booking.cancel();

        // Return tickets to availability
        concert.releaseTickets(booking.getQuantity());

        concertRepository.save(concert);

        var saved = bookingRepository.save(booking);
        AuditLog.committed(log, "Booking cancelled id={}, concertId={} quantity={}", saved.getId(), saved.getConcert().getId(), saved.getQuantity());
        return saved;
    }

    // Retrieve bookings belonging to a user
    @Transactional(readOnly = true)
    public Page<Booking> getUserBookings(
            Long userId, Pageable pageable) {

        if (!userRepository.existsById(userId)) {
            throw new BusinessException(HttpStatus.NOT_FOUND, "user.missing");
        }

        return bookingRepository.findByUserId(userId, pageable);
    }

    // Retrieve a specific booking owned by the user
    @Transactional(readOnly = true)
    public Booking getBookingById(Long bookingId, Long userId) {

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() ->
                        new BusinessException(HttpStatus.NOT_FOUND, "booking.missing"));

        if (!booking.getUser().getId().equals(userId)) {
            throw new BusinessException(HttpStatus.FORBIDDEN, "request.forbidden");
        }

        return booking;
    }
}
