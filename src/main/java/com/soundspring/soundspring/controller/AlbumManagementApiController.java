package com.soundspring.soundspring.controller;

import com.soundspring.soundspring.dto.AlbumRequest;
import com.soundspring.soundspring.service.AlbumManagementService;
import com.soundspring.soundspring.service.MusicApiService.AlbumResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import org.springframework.http.MediaType;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(value = "/api/albums", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Albums (maintainer)", description = "Create, update and delete albums")
@SecurityRequirement(name = "basicAuth")
public class AlbumManagementApiController {

    private final AlbumManagementService albumManagementService;

    public AlbumManagementApiController(AlbumManagementService albumManagementService) {
        this.albumManagementService = albumManagementService;
    }

    @Operation(summary = "Create an album (MAINTAINER)")
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<AlbumResponse> createAlbum(
            @Valid @RequestBody AlbumRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(albumManagementService.createAlbum(request));
    }

    @Operation(summary = "Update an album (MAINTAINER)")
    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public AlbumResponse updateAlbum(
            @PathVariable Long id, @Valid @RequestBody AlbumRequest request) {
        return albumManagementService.updateAlbum(id, request);
    }

    @Operation(summary = "Delete an album (MAINTAINER)",
            description = "Fails with 409 if the album still has songs or reviews.")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteAlbum(@PathVariable Long id) {
        albumManagementService.deleteAlbum(id);
    }
}