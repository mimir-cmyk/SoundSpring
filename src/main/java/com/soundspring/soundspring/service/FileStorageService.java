package com.soundspring.soundspring.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import java.util.UUID;

@Service
public class FileStorageService {

    private final Path uploadDirectory;

    public FileStorageService(
            @Value("${soundspring.upload.dir:uploads}") String uploadDir) {

        this.uploadDirectory = Path.of(uploadDir)
                .toAbsolutePath()
                .normalize();

        try {
            Files.createDirectories(uploadDirectory);
        } catch (IOException e) {
            throw new IllegalStateException(
                    "Could not create upload directory", e);
        }
    }

    public String storeImage(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException(
                    "Please select an image.");
        }

        if (file.getSize() > 5 * 1024 * 1024) {
            throw new IllegalArgumentException(
                    "Image must be smaller than 5 MB.");
        }

        Set<String> allowedTypes = Set.of(
                "image/jpeg",
                "image/png"
        );

        if (file.getContentType() == null ||
                !allowedTypes.contains(file.getContentType())) {
            throw new IllegalArgumentException(
                    "Only JPG and PNG images are allowed.");
        }

        String extension;

        try (InputStream input = file.getInputStream()) {

            var image = ImageIO.read(input);

            if (image == null) {
                throw new IllegalArgumentException(
                        "The uploaded file is not a valid image.");
            }

            extension = switch (file.getContentType()) {
                case "image/png" -> ".png";
                case "image/jpeg" -> ".jpg";
                default -> throw new IllegalArgumentException(
                        "Unsupported image type.");
            };

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Could not read uploaded image.", e);
        }

        String fileName = UUID.randomUUID() + extension;

        Path destination = uploadDirectory.resolve(fileName).normalize();

        if (!destination.startsWith(uploadDirectory)) {
            throw new IllegalArgumentException(
                    "Invalid file path.");
        }

        try (InputStream input = file.getInputStream()) {

            Files.copy(
                    input,
                    destination,
                    StandardCopyOption.REPLACE_EXISTING
            );

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Could not save uploaded image.", e);
        }

        return "/uploads/" + fileName;
    }
}
