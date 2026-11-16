package com.soundspring.soundspring.controller;

import com.soundspring.soundspring.service.ArtistService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/artists")
public class ArtistController {

    private final ArtistService artistService;

    public ArtistController(ArtistService artistService) {
        this.artistService = artistService;
    }

    @GetMapping
    public String listArtists(Model model) {

        model.addAttribute(
                "artists", artistService.getAllArtists());

        return "artists";
    }

    @GetMapping("/{id}")
    public String artistDetails(
            @PathVariable Long id,
            Model model) {

        model.addAttribute(
                "artist", artistService.getArtistById(id));

        model.addAttribute(
                "albums", artistService.getArtistAlbums(id));

        model.addAttribute(
                "concerts", artistService.getArtistConcerts(id));

        return "artist-details";
    }
}
