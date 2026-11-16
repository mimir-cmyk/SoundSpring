package com.soundspring.soundspring.controller;

import com.soundspring.soundspring.service.HomeService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final HomeService homeService;

    public HomeController(HomeService homeService) {
        this.homeService = homeService;
    }

    @GetMapping("/")
    public String home(Model model) {

        model.addAttribute(
                "albums",
                homeService.getFeaturedAlbums()
        );

        model.addAttribute(
                "concerts",
                homeService.getUpcomingConcerts()
        );

        return "index";
    }
}
