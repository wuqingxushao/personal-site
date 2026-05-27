package com.personalsite.controller;

import com.personalsite.common.BusinessException;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

@RestController
public class UploadFileController {

    private final Path uploadRoot;

    public UploadFileController(Path uploadRootPath) {
        this.uploadRoot = uploadRootPath.toAbsolutePath().normalize();
    }

    @GetMapping("/uploads/{filename:.+}")
    public ResponseEntity<Resource> serve(@PathVariable String filename) {
        if (filename == null || filename.isBlank() || filename.contains("..")) {
            throw notFound();
        }

        Path file = uploadRoot.resolve(filename).normalize();
        if (!isUnderUploadRoot(file) || !Files.isRegularFile(file)) {
            throw notFound();
        }

        String contentType = resolveContentType(file, filename);
        long size;
        try {
            size = Files.size(file);
        } catch (IOException ex) {
            throw notFound();
        }

        return ResponseEntity.ok()
                .cacheControl(CacheControl.maxAge(7, TimeUnit.DAYS).cachePublic())
                .contentType(MediaType.parseMediaType(contentType))
                .contentLength(size)
                .body(new FileSystemResource(file));
    }

    private boolean isUnderUploadRoot(Path file) {
        Path absoluteFile = file.toAbsolutePath().normalize();
        return absoluteFile.startsWith(uploadRoot);
    }

    private static String resolveContentType(Path file, String filename) {
        try {
            String probed = Files.probeContentType(file);
            if (probed != null && !probed.isBlank()) {
                return probed;
            }
        } catch (Exception ignored) {
            // Windows 上 probeContentType 偶发失败，改用扩展名推断
        }
        return guessContentTypeFromName(filename);
    }

    private static String guessContentTypeFromName(String filename) {
        String lower = filename.toLowerCase(Locale.ROOT);
        if (lower.endsWith(".png")) {
            return MediaType.IMAGE_PNG_VALUE;
        }
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) {
            return MediaType.IMAGE_JPEG_VALUE;
        }
        if (lower.endsWith(".gif")) {
            return MediaType.IMAGE_GIF_VALUE;
        }
        if (lower.endsWith(".webp")) {
            return "image/webp";
        }
        if (lower.endsWith(".svg")) {
            return "image/svg+xml";
        }
        if (lower.endsWith(".avif")) {
            return "image/avif";
        }
        return MediaType.APPLICATION_OCTET_STREAM_VALUE;
    }

    private static BusinessException notFound() {
        return new BusinessException("FILE_NOT_FOUND", "文件不存在", HttpStatus.NOT_FOUND);
    }
}
