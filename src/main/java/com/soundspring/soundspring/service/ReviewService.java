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

@Service
public class ReviewService {
    private static final Logger log = LoggerFactory.getLogger(ReviewService.class);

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
            throw new BusinessException(HttpStatus.CONFLICT, "review.exists");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new BusinessException(HttpStatus.NOT_FOUND, "user.missing"));

        Album album = albumRepository.findById(albumId)
                .orElseThrow(() ->
                        new BusinessException(HttpStatus.NOT_FOUND, "album.missing"));

        Review review = new Review(rating, comment.trim(), user, album);

        var saved = reviewRepository.save(review);
        AuditLog.committed(log, "Review created id={}, albumId={}", saved.getId(), saved.getAlbum().getId());
        return saved;
    }

    // Edit an existing review
    @Transactional
    public Review updateReview(
            Long reviewId, Long userId,
            Integer rating, String comment) {

        validateReview(rating, comment);

        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() ->
                        new BusinessException(HttpStatus.NOT_FOUND, "review.missing"));

        if (!review.getUser().getId().equals(userId)) {
            throw new BusinessException(HttpStatus.FORBIDDEN, "request.forbidden");
        }

        review.setRating(rating);
        review.setComment(comment.trim());

        var saved = reviewRepository.save(review);
        AuditLog.committed(log, "Review updated id={}, albumId={}", saved.getId(), saved.getAlbum().getId());
        return saved;
    }


    @Transactional
    public void deleteReview(Long reviewId, Long userId) {

        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() ->
                        new BusinessException(HttpStatus.NOT_FOUND, "review.missing"));

        if (!review.getUser().getId().equals(userId)) {
            throw new BusinessException(HttpStatus.FORBIDDEN, "request.forbidden");
        }

        reviewRepository.delete(review);
        AuditLog.committed(log, "Review deleted id={} albumId={}", reviewId, review.getAlbum().getId());
    }

    // Get reviews for an album
    @Transactional(readOnly = true)
    public Page<Review> getAlbumReviews(
            Long albumId, Pageable pageable) {

        if (!albumRepository.existsById(albumId)) {
            throw new BusinessException(HttpStatus.NOT_FOUND, "album.missing");
        }

        return reviewRepository.findByAlbumId(albumId, pageable);
    }

    // Calculate average album rating
    @Transactional(readOnly = true)
    public Double getAverageRating(Long albumId) {

        if (!albumRepository.existsById(albumId)) {
            throw new BusinessException(HttpStatus.NOT_FOUND, "album.missing");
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
            throw new BusinessException(HttpStatus.BAD_REQUEST, "review.rating");
        }

        if (comment == null || comment.isBlank()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "review.empty");
        }

        if (comment.trim().length() > 2000) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "review.length");
        }
    }
    @Transactional(readOnly = true)
    public Review getOwnedReview(Long reviewId, Long userId) {

        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() ->
                        new BusinessException(HttpStatus.NOT_FOUND, "review.missing"));

        if (!review.getUser().getId().equals(userId)) {
            throw new BusinessException(HttpStatus.FORBIDDEN, "request.forbidden");
        }

        return review;
    }
}
