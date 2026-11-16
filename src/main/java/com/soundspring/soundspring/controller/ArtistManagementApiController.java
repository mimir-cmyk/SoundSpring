package com.soundspring.soundspring.controller;

import com.soundspring.soundspring.dto.ArtistRequest;
import com.soundspring.soundspring.service.ArtistManagementService;
import com.soundspring.soundspring.service.ArtistManagementService.ArtistResponse;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/artists")
public class ArtistManagementApiController {

    private final ArtistManagementService artistManagementService;

    public ArtistManagementApiController(
            ArtistManagementService artistManagementService) {
        this.artistManagementService = artistManagementService;
    }

    @PostMapping
    public ResponseEntity<ArtistResponse> createArtist(
            @Valid @RequestBody ArtistRequest request) {

        ArtistResponse artist =
                artistManagementService.createArtist(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(artist);
    }

    @PutMapping("/{id}")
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
