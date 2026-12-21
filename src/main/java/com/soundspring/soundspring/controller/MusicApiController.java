package com.soundspring.soundspring.controller;

import com.soundspring.soundspring.service.MusicApiService;

import org.springframework.http.MediaType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping(value = "/api", produces = MediaType.APPLICATION_JSON_VALUE)
public class MusicApiController {

    private final MusicApiService musicApiService;

    public MusicApiController(MusicApiService musicApiService) {
        this.musicApiService = musicApiService;
    }

    // ARTISTS

    @GetMapping("/artists")
    public List<MusicApiService.ArtistResponse> getArtists() {
        return musicApiService.getArtists();
    }

    @GetMapping("/artists/{id}")
    public MusicApiService.ArtistResponse getArtist(
            @PathVariable Long id) {

        return musicApiService.getArtist(id);
    }

    // ALBUMS

    @GetMapping("/albums")
    public Page<MusicApiService.AlbumResponse> getAlbums(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "title") String sortBy) {

        return musicApiService.getAlbums(
                createPageable(page, size, sortBy,
                        Set.of("id", "title", "releaseYear"))
        );
    }

    @GetMapping("/albums/{id}")
    public MusicApiService.AlbumResponse getAlbum(
            @PathVariable Long id) {

        return musicApiService.getAlbum(id);
    }

    // CONCERTS

    @GetMapping("/concerts")
    public Page<MusicApiService.ConcertResponse> getConcerts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "concertDate") String sortBy) {

        return musicApiService.getConcerts(
                createPageable(page, size, sortBy,
                        Set.of("id", "title", "concertDate",
                                "ticketPrice", "city"))
        );
    }

    @GetMapping("/concerts/{id}")
    public MusicApiService.ConcertResponse getConcert(
            @PathVariable Long id) {

        return musicApiService.getConcert(id);
    }

    private PageRequest createPageable(
            int page,
            int size,
            String sortBy,
            Set<String> allowedFields) {

        if (page < 0 || size < 1 || size > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid pagination parameters");
        }

        if (!allowedFields.contains(sortBy)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid sorting field");
        }

        return PageRequest.of(
                page,
                size,
                Sort.by(sortBy)
        );
    }
}