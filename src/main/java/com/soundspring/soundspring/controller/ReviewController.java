package com.soundspring.soundspring.controller;

import org.springframework.context.i18n.LocaleContextHolder;
import com.soundspring.soundspring.config.ApiMessages;
import com.soundspring.soundspring.exception.BusinessException;
import com.soundspring.soundspring.dto.ReviewRequest;
import com.soundspring.soundspring.entity.Review;
import com.soundspring.soundspring.service.ReviewService;
import com.soundspring.soundspring.service.UserService;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
@RequestMapping("/reviews")
public class ReviewController {

    private final ApiMessages messages;

    private String message(String key) {
        return messages.get(key, LocaleContextHolder.getLocale());
    }

    private final ReviewService reviewService;
    private final UserService userService;

    public ReviewController(
            ReviewService reviewService,
            UserService userService,
            ApiMessages messages) {
        this.messages = messages;
        this.reviewService = reviewService;
        this.userService = userService;
    }

    // Submit a new review
    @PostMapping("/albums/{albumId}")
    public String createReview(
            @PathVariable Long albumId,
            @Valid @ModelAttribute ReviewRequest request,
            BindingResult result,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        String redirect = "redirect:/albums/" + albumId;

        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute(
                    "reviewError",
                    result.getAllErrors().get(0).getDefaultMessage());
            return redirect;
        }

        Long userId = userService.getUserIdByUsername(
                principal.getName());

        try {
            reviewService.createReview(
                    userId, albumId,
                    request.getRating(),
                    request.getComment());

            redirectAttributes.addFlashAttribute(
                    "reviewSuccess", message("web.feedback.review"));

        } catch (BusinessException e) {
            if (e.getStatus().is5xxServerError()) throw e;
            redirectAttributes.addFlashAttribute(
                    "reviewError", message(e.getKey()));
        }

        return redirect;
    }

    // Display edit form
    @GetMapping("/{reviewId}/edit")
    public String editReviewPage(
            @PathVariable Long reviewId,
            Principal principal,
            Model model) {

        Long userId = userService.getUserIdByUsername(
                principal.getName());

        Review review = reviewService.getOwnedReview(
                reviewId, userId);

        ReviewRequest request = new ReviewRequest();
        request.setRating(review.getRating());
        request.setComment(review.getComment());

        model.addAttribute("review", review);
        model.addAttribute("reviewRequest", request);

        return "review-edit";
    }

    // Save edited review
    @PostMapping("/{reviewId}/edit")
    public String updateReview(
            @PathVariable Long reviewId,
            @Valid @ModelAttribute("reviewRequest")
            ReviewRequest request,
            BindingResult result,
            Principal principal,
            Model model) {

        Long userId = userService.getUserIdByUsername(
                principal.getName());

        Review review = reviewService.getOwnedReview(
                reviewId, userId);

        if (result.hasErrors()) {
            model.addAttribute("review", review);
            return "review-edit";
        }

        reviewService.updateReview(
                reviewId, userId,
                request.getRating(),
                request.getComment());

        return "redirect:/albums/" + review.getAlbum().getId();
    }


    @PostMapping("/{reviewId}/delete")
    public String deleteReview(
            @PathVariable Long reviewId,
            Principal principal) {

        Long userId = userService.getUserIdByUsername(
                principal.getName());

        Review review = reviewService.getOwnedReview(
                reviewId, userId);

        Long albumId = review.getAlbum().getId();

        reviewService.deleteReview(reviewId, userId);

        return "redirect:/albums/" + albumId;
    }
}
