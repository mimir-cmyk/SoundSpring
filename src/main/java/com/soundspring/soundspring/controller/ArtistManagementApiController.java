package com.soundspring.soundspring.controller;

import com.soundspring.soundspring.dto.ArtistRequest;
import com.soundspring.soundspring.service.ArtistManagementService;
import com.soundspring.soundspring.service.ArtistManagementService.ArtistResponse;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;

import org.springframework.http.MediaType;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(value = "/api/artists", produces = MediaType.APPLICATION_JSON_VALUE)
@SecurityRequirement(name = "basicAuth")
public class ArtistManagementApiController {

    private final ArtistManagementService artistManagementService;

    public ArtistManagementApiController(
            ArtistManagementService artistManagementService) {
        this.artistManagementService = artistManagementService;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ArtistResponse> createArtist(
            @Valid @RequestBody ArtistRequest request) {

        ArtistResponse artist =
                artistManagementService.createArtist(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(artist);
    }

    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ArtistResponse updateArtist(
            @PathVariable Long id,
            @Valid @RequestBody ArtistRequest request) {

        return artistManagementService.updateArtist(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteArtist(@PathVariable Long id) {
        artistManagementService.deleteArtist(id);
    }
}