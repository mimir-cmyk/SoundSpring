package com.soundspring.soundspring.dto;

import jakarta.validation.constraints.*;

public class ReviewRequest {

    @NotNull(message = "{validation.NotNull}")
    @Min(value = 1, message = "{validation.Min}")
    @Max(value = 5, message = "{validation.Max}")
    private Integer rating;

    @NotBlank(message = "{validation.NotBlank}")
    @Size(max = 2000, message = "{validation.Size}")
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
