package com.soundspring.soundspring.service;

import com.soundspring.soundspring.entity.*;
import com.soundspring.soundspring.repository.*;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class BookingService {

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

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Ticket quantity must be positive");
        }

        // Lock concert to prevent simultaneous overbooking
        Concert concert = concertRepository
                .findByIdForUpdate(concertId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Concert not found"));

        // Prevent reservations for past concerts
        if (!concert.getConcertDate()
                .isAfter(LocalDateTime.now())) {

            throw new IllegalStateException(
                    "Cannot book a past concert");
        }

        if (concert.getAvailableTickets() < quantity) {
            throw new IllegalStateException(
                    "Not enough tickets available");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "User not found"));

        // Decrease available tickets
        concert.reserveTickets(quantity);

        // Calculate total price through Booking constructor
        Booking booking = new Booking(quantity, user, concert);

        // Save both changes in one transaction
        concertRepository.save(concert);

        return bookingRepository.save(booking);
    }


    @Transactional
    public Booking cancelBooking(Long bookingId, Long userId) {

        Booking booking = bookingRepository.findByIdForUpdate(bookingId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Booking not found"));

        // A user can only cancel their own booking
        if (!booking.getUser().getId().equals(userId)) {
            throw new SecurityException(
                    "You cannot cancel another user's booking");
        }

        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new IllegalStateException(
                    "Booking is already cancelled");
        }

        // Lock concert before modifying availability
        Concert concert = concertRepository
                .findByIdForUpdate(booking.getConcert().getId())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Concert not found"));

        if (!concert.getConcertDate()
                .isAfter(LocalDateTime.now())) {
            throw new IllegalStateException(
                    "Cannot cancel a past concert booking");
        }

        booking.cancel();

        // Return tickets to availability
        concert.releaseTickets(booking.getQuantity());

        concertRepository.save(concert);

        return bookingRepository.save(booking);
    }

    // Retrieve bookings belonging to a user
    @Transactional(readOnly = true)
    public Page<Booking> getUserBookings(
            Long userId, Pageable pageable) {

        if (!userRepository.existsById(userId)) {
            throw new IllegalArgumentException(
                    "User not found");
        }

        return bookingRepository.findByUserId(userId, pageable);
    }

    // Retrieve a specific booking owned by the user
    @Transactional(readOnly = true)
    public Booking getBookingById(Long bookingId, Long userId) {

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Booking not found"));

        if (!booking.getUser().getId().equals(userId)) {
            throw new SecurityException(
                    "Access denied");
        }

        return booking;
    }
}
