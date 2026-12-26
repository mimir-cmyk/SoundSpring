package com.soundspring.soundspring.controller;

import java.util.stream.IntStream;
import com.soundspring.soundspring.service.ConcertService;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@Controller
@RequestMapping("/concerts")
public class ConcertController {

    private final ConcertService concertService;

    public ConcertController(ConcertService concertService) {
        this.concertService = concertService;
    }

    @GetMapping
    public String listConcerts(
            @RequestParam(required = false) Long artistId,
            @RequestParam(required = false) String city,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fromDate,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate toDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "6") int size,
            @RequestParam(defaultValue = "concertDate") String sortBy,
            @RequestParam(defaultValue = "asc") String direction,
            Model model) {

        var concerts = concertService.searchConcerts(
                artistId, city, fromDate, toDate,
                page, size, sortBy, direction);

        model.addAttribute("concerts", concerts);
        model.addAttribute("artists", concertService.getAllArtists());

        model.addAttribute("artistId", artistId);
        model.addAttribute("city", city);
        model.addAttribute("fromDate", fromDate);
        model.addAttribute("toDate", toDate);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("direction", direction);
        model.addAttribute("size", size);

        model.addAttribute("pageNumbers",
                IntStream
                        .range(0, concerts.getTotalPages())
                        .boxed().toList());

        return "concerts";
    }

    @GetMapping("/{id}")
    public String concertDetails(
            @PathVariable Long id,
            Model model) {

        model.addAttribute(
                "concert", concertService.getConcertById(id));

        return "concert-details";
    }
}
