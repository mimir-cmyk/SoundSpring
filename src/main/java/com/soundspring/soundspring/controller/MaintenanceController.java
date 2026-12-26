package com.soundspring.soundspring.controller;

import org.springframework.context.i18n.LocaleContextHolder;
import com.soundspring.soundspring.config.ApiMessages;
import com.soundspring.soundspring.exception.BusinessException;
import com.soundspring.soundspring.service.MaintenanceService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/maintenance")
public class MaintenanceController {

    private final ApiMessages messages;

    private String message(String key) {
        return messages.get(key, LocaleContextHolder.getLocale());
    }

    private final MaintenanceService maintenanceService;

    public MaintenanceController(MaintenanceService maintenanceService,
            ApiMessages messages) {
        this.messages = messages;
        this.maintenanceService = maintenanceService;
    }

    // Display the upload page
    @GetMapping
    public String maintenancePage(Model model) {

        model.addAttribute("albums", maintenanceService.getAlbums());
        model.addAttribute("concerts", maintenanceService.getConcerts());

        return "maintenance";
    }

    // Upload an album cover
    @PostMapping("/albums/{albumId}/cover")
    public String uploadAlbumCover(
            @PathVariable Long albumId,
            @RequestParam("file") MultipartFile file,
            RedirectAttributes redirectAttributes) {

        try {
            maintenanceService.uploadAlbumCover(albumId, file);

            redirectAttributes.addFlashAttribute(
                    "success", message("web.feedback.cover"));

        } catch (BusinessException e) {
            if (e.getStatus().is5xxServerError()) throw e;
            redirectAttributes.addFlashAttribute("error", message(e.getKey()));
        }

        return "redirect:/maintenance";
    }

    // Upload a concert poster
    @PostMapping("/concerts/{concertId}/poster")
    public String uploadConcertPoster(
            @PathVariable Long concertId,
            @RequestParam("file") MultipartFile file,
            RedirectAttributes redirectAttributes) {

        try {
            maintenanceService.uploadConcertPoster(concertId, file);

            redirectAttributes.addFlashAttribute(
                    "success", message("web.feedback.poster"));

        } catch (BusinessException e) {
            if (e.getStatus().is5xxServerError()) throw e;
            redirectAttributes.addFlashAttribute("error", message(e.getKey()));
        }

        return "redirect:/maintenance";
    }
}
