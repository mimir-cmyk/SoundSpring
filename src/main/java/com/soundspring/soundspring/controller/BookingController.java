package com.soundspring.soundspring.controller;

import com.soundspring.soundspring.service.BookingService;
import com.soundspring.soundspring.service.UserService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.security.Principal;

@Controller
@RequestMapping("/bookings")
public class BookingController {

    private final BookingService bookingService;
    private final UserService userService;

    public BookingController(
            BookingService bookingService,
            UserService userService) {
        this.bookingService = bookingService;
        this.userService = userService;
    }

    // Display reservations belonging to the logged-in user
    @GetMapping
    public String myBookings(Principal principal, Model model) {

        Long userId = userService.getUserIdByUsername(
                principal.getName());

        var bookings = bookingService.getUserBookings(
                userId,
                PageRequest.of(
                        0,
                        20,
                        Sort.by(Sort.Direction.DESC, "bookedAt")
                )
        );

        model.addAttribute("bookings", bookings);

        return "bookings";
    }

    // Reserve tickets for a concert
    @PostMapping("/concerts/{concertId}")
    public String reserveTickets(
            @PathVariable Long concertId,
            @RequestParam int quantity,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        Long userId = userService.getUserIdByUsername(
                principal.getName());

        try {
            bookingService.reserveTickets(
                    userId, concertId, quantity);

            redirectAttributes.addFlashAttribute(
                    "success", "Tickets reserved successfully!");

            return "redirect:/bookings";

        } catch (IllegalArgumentException | IllegalStateException e) {

            redirectAttributes.addFlashAttribute(
                    "error", e.getMessage());

            return "redirect:/concerts/" + concertId;
        }
    }


    @PostMapping("/{bookingId}/cancel")
    public String cancelBooking(
            @PathVariable Long bookingId,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        Long userId = userService.getUserIdByUsername(
                principal.getName());

        try {
            bookingService.cancelBooking(bookingId, userId);

            redirectAttributes.addFlashAttribute(
                    "success", "Booking cancelled successfully!");

        } catch (IllegalArgumentException | IllegalStateException e) {

            redirectAttributes.addFlashAttribute(
                    "error", e.getMessage());
        }

        return "redirect:/bookings";
    }
}
