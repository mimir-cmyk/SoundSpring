package com.soundspring.soundspring.controller;

import org.springframework.context.i18n.LocaleContextHolder;
import com.soundspring.soundspring.config.ApiMessages;
import com.soundspring.soundspring.exception.BusinessException;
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

    private final ApiMessages messages;

    private String message(String key) {
        return messages.get(key, LocaleContextHolder.getLocale());
    }

    private final BookingService bookingService;
    private final UserService userService;

    public BookingController(
            BookingService bookingService,
            UserService userService,
            ApiMessages messages) {
        this.messages = messages;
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
                    "success", message("web.feedback.reserved"));

            return "redirect:/bookings";

        } catch (BusinessException e) {
            if (e.getStatus().is5xxServerError()) throw e;

            redirectAttributes.addFlashAttribute(
                    "error", message(e.getKey()));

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
                    "success", message("web.feedback.cancelled"));

        } catch (BusinessException e) {
            if (e.getStatus().is5xxServerError()) throw e;

            redirectAttributes.addFlashAttribute(
                    "error", message(e.getKey()));
        }

        return "redirect:/bookings";
    }
}
