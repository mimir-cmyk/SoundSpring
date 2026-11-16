package com.soundspring.soundspring.controller;

import com.soundspring.soundspring.service.AlbumService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import com.soundspring.soundspring.service.ReviewService;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import com.soundspring.soundspring.service.UserService;
import com.soundspring.soundspring.dto.ReviewRequest;
import java.security.Principal;

@Controller
@RequestMapping("/albums")
public class AlbumController {

    private final AlbumService albumService;
    private final ReviewService reviewService;
    private final UserService userService;

    public AlbumController(
            AlbumService albumService,
            ReviewService reviewService,
            UserService userService) {

        this.albumService = albumService;
        this.reviewService = reviewService;
        this.userService = userService;
    }

    @GetMapping
    public String listAlbums(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) Long artistId,
            @RequestParam(required = false) Long genreId,
            @RequestParam(required = false) Integer year,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "6") int size,
            @RequestParam(defaultValue = "title") String sortBy,
            @RequestParam(defaultValue = "asc") String direction,
            Model model) {

        var albums = albumService.searchAlbums(
                title, artistId, genreId, year,
                page, size, sortBy, direction);

        model.addAttribute("albums", albums);
        model.addAttribute("artists", albumService.getAllArtists());
        model.addAttribute("genres", albumService.getAllGenres());

        model.addAttribute("title", title);
        model.addAttribute("artistId", artistId);
        model.addAttribute("genreId", genreId);
        model.addAttribute("year", year);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("direction", direction);

        return "albums";
    }
    @GetMapping("/{id}")
    public String albumDetails(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") int page,
            Principal principal,
            Model model) {

        var album = albumService.getAlbumById(id);

        var reviews = reviewService.getAlbumReviews(
                id,
                PageRequest.of(
                        Math.max(0, page),
                        5,
                        Sort.by("createdAt").descending()
                )
        );

        model.addAttribute("album", album);
        model.addAttribute("songs", albumService.getAlbumSongs(id));
        model.addAttribute("reviews", reviews);
        model.addAttribute("averageRating",
                reviewService.getAverageRating(id));
        model.addAttribute("reviewRequest", new ReviewRequest());
        model.addAttribute("loggedIn", principal != null);

        if (principal != null) {
            Long userId = userService.getUserIdByUsername(
                    principal.getName());

            model.addAttribute("myReview",
                    reviewService.getUserReview(userId, id));
        }
        return "album-details";
    }
}
