package com.soundspring.soundspring.controller;

import com.soundspring.soundspring.repository.GenreRepository;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.http.MediaType;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(value = "/api/genres", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Genres", description = "Read-only list of genres")
public class GenreApiController {

    public record GenreResponse(Long id, String name) {}

    private final GenreRepository genreRepository;

    public GenreApiController(GenreRepository genreRepository) {
        this.genreRepository = genreRepository;
    }

    @Operation(summary = "List all genres")
    @GetMapping
    public List<GenreResponse> getGenres() {
        return genreRepository.findAll(Sort.by("name")).stream()
                .map(g -> new GenreResponse(g.getId(), g.getName()))
                .toList();
    }
}