package com.soundspring.soundspring.dto;

import jakarta.validation.constraints.*;

public class ReviewRequest {

    @NotNull(message = "Please select a rating")
    @Min(value = 1, message = "Minimum rating is 1")
    @Max(value = 5, message = "Maximum rating is 5")
    private Integer rating;

    @NotBlank(message = "Comment cannot be empty")
    @Size(max = 2000, message = "Maximum 2000 characters")
    private String comment;

    public Integer getRating() {
        return rating;
    }

    public void setRating(Integer rating) {
        this.rating = rating;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }
}
