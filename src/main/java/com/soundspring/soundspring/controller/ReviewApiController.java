package com.soundspring.soundspring.controller;

import com.soundspring.soundspring.dto.ReviewRequest;
import com.soundspring.soundspring.entity.Review;
import com.soundspring.soundspring.service.ReviewService;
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

import java.security.Principal;
import java.time.LocalDateTime;

@RestController
@RequestMapping(value = "/api/reviews", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Reviews", description = "Album reviews")
public class ReviewApiController {

    public record ReviewResponse(
            Long id, Integer rating, String comment, Long albumId,
            String username, LocalDateTime createdAt, LocalDateTime updatedAt) {}

    private final ReviewService reviewService;
    private final UserService userService;

    public ReviewApiController(ReviewService reviewService, UserService userService) {
        this.reviewService = reviewService;
        this.userService = userService;
    }

    @Operation(summary = "List reviews of an album (public)")
    @GetMapping("/albums/{albumId}")
    public Page<ReviewResponse> getAlbumReviews(
            @PathVariable Long albumId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        PageRequest pageable = PageRequest.of(
                Math.max(page, 0),
                Math.min(Math.max(size, 1), 100),
                Sort.by(Sort.Direction.DESC, "createdAt"));

        return reviewService.getAlbumReviews(albumId, pageable).map(this::toResponse);
    }

    @Operation(summary = "Get one of my reviews")
    @SecurityRequirement(name = "basicAuth")
    @GetMapping("/{reviewId}")
    public ReviewResponse getReview(@PathVariable Long reviewId, Principal principal) {
        Long userId = userService.getUserIdByUsername(principal.getName());
        return toResponse(reviewService.getOwnedReview(reviewId, userId));
    }

    @Operation(summary = "Create a review for an album",
            description = "One review per user per album (409 if it already exists).")
    @SecurityRequirement(name = "basicAuth")
    @PostMapping(value = "/albums/{albumId}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ReviewResponse> createReview(
            @PathVariable Long albumId,
            @Valid @RequestBody ReviewRequest request,
            Principal principal) {

        Long userId = userService.getUserIdByUsername(principal.getName());
        Review review = reviewService.createReview(
                userId, albumId, request.getRating(), request.getComment());

        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(review));
    }

    @Operation(summary = "Update my review")
    @SecurityRequirement(name = "basicAuth")
    @PutMapping(value = "/{reviewId}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ReviewResponse updateReview(
            @PathVariable Long reviewId,
            @Valid @RequestBody ReviewRequest request,
            Principal principal) {

        Long userId = userService.getUserIdByUsername(principal.getName());
        return toResponse(reviewService.updateReview(
                reviewId, userId, request.getRating(), request.getComment()));
    }

    @Operation(summary = "Delete my review")
    @SecurityRequirement(name = "basicAuth")
    @DeleteMapping("/{reviewId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteReview(@PathVariable Long reviewId, Principal principal) {
        Long userId = userService.getUserIdByUsername(principal.getName());
        reviewService.deleteReview(reviewId, userId);
    }

    private ReviewResponse toResponse(Review review) {
        return new ReviewResponse(
                review.getId(), review.getRating(), review.getComment(),
                review.getAlbum().getId(), review.getUser().getUsername(),
                review.getCreatedAt(), review.getUpdatedAt());
    }
}