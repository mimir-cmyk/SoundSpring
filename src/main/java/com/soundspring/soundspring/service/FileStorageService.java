package com.soundspring.soundspring.service;

import com.soundspring.soundspring.exception.BusinessException;
import org.springframework.http.HttpStatus;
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
            throw new BusinessException(HttpStatus.INTERNAL_SERVER_ERROR, "upload.storage", e);
        }
    }

    public String storeImage(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "upload.empty");
        }

        if (file.getSize() > 5 * 1024 * 1024) {
            throw new BusinessException(HttpStatus.PAYLOAD_TOO_LARGE, "upload.large");
        }

        Set<String> allowedTypes = Set.of(
                "image/jpeg",
                "image/png"
        );

        if (file.getContentType() == null ||
                !allowedTypes.contains(file.getContentType())) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "upload.type");
        }

        String extension;

        try (InputStream input = file.getInputStream()) {

            var image = ImageIO.read(input);

            if (image == null) {
                throw new BusinessException(HttpStatus.BAD_REQUEST, "upload.invalid");
            }

            extension = switch (file.getContentType()) {
                case "image/png" -> ".png";
                case "image/jpeg" -> ".jpg";
                default -> throw new BusinessException(HttpStatus.BAD_REQUEST, "upload.type");
            };

        } catch (IOException e) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "upload.invalid", e);
        }

        String fileName = UUID.randomUUID() + extension;

        Path destination = uploadDirectory.resolve(fileName).normalize();

        if (!destination.startsWith(uploadDirectory)) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "upload.invalid");
        }

        try (InputStream input = file.getInputStream()) {

            Files.copy(
                    input,
                    destination,
                    StandardCopyOption.REPLACE_EXISTING
            );

        } catch (IOException e) {
            throw new BusinessException(HttpStatus.INTERNAL_SERVER_ERROR, "upload.storage", e);
        }

        return "/uploads/" + fileName;
    }
}
