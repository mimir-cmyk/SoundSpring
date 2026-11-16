package com.soundspring.soundspring.service;

import com.soundspring.soundspring.entity.*;
import com.soundspring.soundspring.repository.*;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final UserRepository userRepository;
    private final AlbumRepository albumRepository;

    public ReviewService(
            ReviewRepository reviewRepository,
            UserRepository userRepository,
            AlbumRepository albumRepository) {

        this.reviewRepository = reviewRepository;
        this.userRepository = userRepository;
        this.albumRepository = albumRepository;
    }

    // Submit a new album review
    @Transactional
    public Review createReview(
            Long userId, Long albumId,
            Integer rating, String comment) {

        validateReview(rating, comment);

        if (reviewRepository.existsByUserIdAndAlbumId(
                userId, albumId)) {
            throw new IllegalStateException(
                    "You have already reviewed this album");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        Album album = albumRepository.findById(albumId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Album not found"));

        Review review = new Review(rating, comment.trim(), user, album);

        return reviewRepository.save(review);
    }

    // Edit an existing review
    @Transactional
    public Review updateReview(
            Long reviewId, Long userId,
            Integer rating, String comment) {

        validateReview(rating, comment);

        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Review not found"));

        if (!review.getUser().getId().equals(userId)) {
            throw new SecurityException(
                    "You cannot edit another user's review");
        }

        review.setRating(rating);
        review.setComment(comment.trim());

        return reviewRepository.save(review);
    }


    @Transactional
    public void deleteReview(Long reviewId, Long userId) {

        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Review not found"));

        if (!review.getUser().getId().equals(userId)) {
            throw new SecurityException(
                    "You cannot delete another user's review");
        }

        reviewRepository.delete(review);
    }

    // Get reviews for an album
    @Transactional(readOnly = true)
    public Page<Review> getAlbumReviews(
            Long albumId, Pageable pageable) {

        if (!albumRepository.existsById(albumId)) {
            throw new IllegalArgumentException("Album not found");
        }

        return reviewRepository.findByAlbumId(albumId, pageable);
    }

    // Calculate average album rating
    @Transactional(readOnly = true)
    public Double getAverageRating(Long albumId) {

        if (!albumRepository.existsById(albumId)) {
            throw new IllegalArgumentException("Album not found");
        }

        Double average = reviewRepository
                .findAverageRatingByAlbumId(albumId);

        return average != null ? average : 0.0;
    }

    // Retrieve the user's review of an album
    @Transactional(readOnly = true)
    public Review getUserReview(Long userId, Long albumId) {

        return reviewRepository
                .findByUserIdAndAlbumId(userId, albumId)
                .orElse(null);
    }

    private void validateReview(Integer rating, String comment) {

        if (rating == null || rating < 1 || rating > 5) {
            throw new IllegalArgumentException(
                    "Rating must be between 1 and 5");
        }

        if (comment == null || comment.isBlank()) {
            throw new IllegalArgumentException(
                    "Review comment cannot be empty");
        }

        if (comment.trim().length() > 2000) {
            throw new IllegalArgumentException(
                    "Review comment cannot exceed 2000 characters");
        }
    }
    @Transactional(readOnly = true)
    public Review getOwnedReview(Long reviewId, Long userId) {

        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Review not found"));

        if (!review.getUser().getId().equals(userId)) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "You cannot access another user's review");
        }

        return review;
    }
}
