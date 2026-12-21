package com.soundspring.soundspring.controller;

import com.soundspring.soundspring.dto.BookingRequest;
import com.soundspring.soundspring.entity.Booking;
import com.soundspring.soundspring.entity.BookingStatus;
import com.soundspring.soundspring.service.BookingService;
import com.soundspring.soundspring.service.UserService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import org.springframework.http.MediaType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.security.Principal;
import java.time.LocalDateTime;

@RestController
@RequestMapping(value = "/api/bookings", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Bookings", description = "Concert ticket reservations of the logged-in user")
@SecurityRequirement(name = "basicAuth")
public class BookingApiController {

    public record BookingResponse(
            Long id, Long concertId, String concertTitle, Integer quantity,
            BigDecimal totalPrice, BookingStatus status, LocalDateTime bookedAt) {}

    private final BookingService bookingService;
    private final UserService userService;

    public BookingApiController(BookingService bookingService, UserService userService) {
        this.bookingService = bookingService;
        this.userService = userService;
    }

    @Operation(summary = "List my bookings")
    @GetMapping
    public Page<BookingResponse> getMyBookings(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Principal principal) {

        Long userId = userService.getUserIdByUsername(principal.getName());

        return bookingService.getUserBookings(userId,
                        PageRequest.of(Math.max(page, 0),
                                Math.min(Math.max(size, 1), 100),
                                Sort.by(Sort.Direction.DESC, "bookedAt")))
                .map(this::toResponse);
    }

    @Operation(summary = "Get one of my bookings")
    @GetMapping("/{bookingId}")
    public BookingResponse getBooking(@PathVariable Long bookingId, Principal principal) {
        Long userId = userService.getUserIdByUsername(principal.getName());
        return toResponse(bookingService.getBookingById(bookingId, userId));
    }

    @Operation(summary = "Reserve tickets for a concert",
            description = "409 if the concert is sold out or already in the past.")
    @PostMapping(value = "/concerts/{concertId}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<BookingResponse> reserveTickets(
            @PathVariable Long concertId,
            @Valid @RequestBody BookingRequest request,
            Principal principal) {

        Long userId = userService.getUserIdByUsername(principal.getName());
        Booking booking = bookingService.reserveTickets(userId, concertId, request.quantity());
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(booking));
    }

    @Operation(summary = "Cancel one of my bookings",
            description = "The booking is kept with status CANCELLED and the tickets are released.")
    @PutMapping("/{bookingId}/cancel")
    public BookingResponse cancelBooking(@PathVariable Long bookingId, Principal principal) {
        Long userId = userService.getUserIdByUsername(principal.getName());
        return toResponse(bookingService.cancelBooking(bookingId, userId));
    }

    private BookingResponse toResponse(Booking booking) {
        return new BookingResponse(
                booking.getId(),
                booking.getConcert().getId(),
                booking.getConcert().getTitle(),
                booking.getQuantity(),
                booking.getTotalPrice(),
                booking.getStatus(),
                booking.getBookedAt());
    }
}