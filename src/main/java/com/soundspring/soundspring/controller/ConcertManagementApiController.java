package com.soundspring.soundspring.controller;

import com.soundspring.soundspring.dto.ConcertRequest;
import com.soundspring.soundspring.service.ConcertManagementService;
import com.soundspring.soundspring.service.MusicApiService.ConcertResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import org.springframework.http.MediaType;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(value = "/api/concerts", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Concerts (maintainer)", description = "Create, update and delete concerts")
@SecurityRequirement(name = "basicAuth")
public class ConcertManagementApiController {

    private final ConcertManagementService concertManagementService;

    public ConcertManagementApiController(ConcertManagementService concertManagementService) {
        this.concertManagementService = concertManagementService;
    }

    @Operation(summary = "Create a concert (MAINTAINER)")
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ConcertResponse> createConcert(
            @Valid @RequestBody ConcertRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(concertManagementService.createConcert(request));
    }

    @Operation(summary = "Update a concert (MAINTAINER)")
    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ConcertResponse updateConcert(
            @PathVariable Long id, @Valid @RequestBody ConcertRequest request) {
        return concertManagementService.updateConcert(id, request);
    }

    @Operation(summary = "Delete a concert (MAINTAINER)",
            description = "Fails with 409 if the concert has bookings.")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteConcert(@PathVariable Long id) {
        concertManagementService.deleteConcert(id);
    }
}