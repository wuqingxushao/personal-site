package com.personalsite.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.personalsite.common.BusinessException;
import com.personalsite.common.PageMeta;
import com.personalsite.domain.dto.MediaDto;
import com.personalsite.domain.dto.MediaUpdateRequest;
import com.personalsite.domain.entity.MediaEntity;
import com.personalsite.mapper.MediaMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Lazy;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
public class MediaService {

    private static final Logger log = LoggerFactory.getLogger(MediaService.class);
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(
            ".jpg", ".jpeg", ".png", ".gif", ".webp", ".svg", ".avif"
    );

    private final MediaMapper mediaMapper;
    private final WeatherPreferencesService weatherPreferencesService;
    private final Path uploadRoot;

    public MediaService(
            MediaMapper mediaMapper,
            @Lazy WeatherPreferencesService weatherPreferencesService,
            Path uploadRootPath
    ) {
        this.mediaMapper = mediaMapper;
        this.weatherPreferencesService = weatherPreferencesService;
        this.uploadRoot = uploadRootPath;
    }

    public MediaListResult list(Long page, Long size, String mimeType) {
        LambdaQueryWrapper<MediaEntity> query = new LambdaQueryWrapper<MediaEntity>()
                .orderByDesc(MediaEntity::getCreatedAt);
        if (mimeType != null && !mimeType.isBlank()) {
            String filter = mimeType.trim();
            if (filter.contains("/")) {
                query.likeRight(MediaEntity::getMimeType, filter);
            } else {
                query.likeRight(MediaEntity::getMimeType, filter + "/");
            }
        }

        if (page != null && size != null) {
            long safePage = Math.max(page, 1);
            long safeSize = Math.min(Math.max(size, 1), 100);
            Page<MediaEntity> result = mediaMapper.selectPage(new Page<>(safePage, safeSize), query);
            List<MediaDto> items = result.getRecords().stream().map(this::toDto).toList();
            return new MediaListResult(items, new PageMeta(safePage, safeSize, result.getTotal()));
        }

        List<MediaDto> items = mediaMapper.selectList(query).stream().map(this::toDto).toList();
        return new MediaListResult(items, null);
    }

    public MediaDto get(Long id) {
        MediaEntity entity = requireMedia(id);
        return toDto(entity);
    }

    @Transactional
    public MediaDto upload(MultipartFile file) {
        return upload(file, null);
    }

    @Transactional
    public MediaDto upload(MultipartFile file, String purpose) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("EMPTY_FILE", "请选择文件", HttpStatus.BAD_REQUEST);
        }
        if (file.getSize() <= 0) {
            throw new BusinessException("EMPTY_FILE", "文件内容为空", HttpStatus.BAD_REQUEST);
        }

        String original = file.getOriginalFilename();
        String ext = normalizeExtension(original);
        if (ext.isEmpty()) {
            ext = extensionFromContentType(file.getContentType());
        }
        if (ext.isEmpty() || !ALLOWED_EXTENSIONS.contains(ext)) {
            throw new BusinessException(
                    "UNSUPPORTED_FILE",
                    "仅支持 JPG、PNG、GIF、WebP、SVG、AVIF 图片",
                    HttpStatus.BAD_REQUEST
            );
        }

        String filename = buildStorageFilename(purpose, ext);
        Path target = uploadRoot.resolve(filename).normalize();
        if (!target.startsWith(uploadRoot)) {
            throw new BusinessException("UPLOAD_FAILED", "非法文件名", HttpStatus.BAD_REQUEST);
        }

        try {
            Files.createDirectories(uploadRoot);
            try (InputStream input = file.getInputStream()) {
                Files.copy(input, target, StandardCopyOption.REPLACE_EXISTING);
            }
            if (!Files.isRegularFile(target) || Files.size(target) <= 0) {
                Files.deleteIfExists(target);
                throw new BusinessException("UPLOAD_FAILED", "文件保存失败", HttpStatus.INTERNAL_SERVER_ERROR);
            }

            MediaEntity entity = new MediaEntity();
            entity.setUrl("/uploads/" + filename);
            entity.setAltText(filename);
            entity.setMimeType(resolveMimeType(file.getContentType(), ext));
            entity.setFileSize(Files.size(target));
            mediaMapper.insert(entity);
            return toDto(entity);
        } catch (IOException ex) {
            try {
                Files.deleteIfExists(target);
            } catch (IOException cleanupEx) {
                log.debug("Failed to remove partial upload {}: {}", target, cleanupEx.toString());
            }
            log.warn("Media upload failed for {}: {}", original, ex.toString());
            throw new BusinessException("UPLOAD_FAILED", "文件保存失败，请稍后重试", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Transactional
    public MediaDto update(Long id, MediaUpdateRequest request) {
        MediaEntity entity = requireMedia(id);
        if (request.altText() != null) {
            entity.setAltText(request.altText().trim());
        }
        mediaMapper.updateById(entity);
        return toDto(mediaMapper.selectById(id));
    }

    @Transactional
    public void delete(Long id) {
        MediaEntity entity = requireMedia(id);
        weatherPreferencesService.detachMediaReferences(id);
        if (mediaMapper.countContentReferences(id) > 0) {
            throw new BusinessException(
                    "MEDIA_IN_USE",
                    "该文件仍被作品、文章或关于页引用，无法删除；请先在对应内容中更换封面或头像",
                    HttpStatus.CONFLICT
            );
        }
        deleteFileQuietly(entity.getUrl());
        if (mediaMapper.deleteById(id) == 0) {
            throw notFound();
        }
    }

    private MediaEntity requireMedia(Long id) {
        MediaEntity entity = mediaMapper.selectById(id);
        if (entity == null) {
            throw notFound();
        }
        return entity;
    }

    private MediaDto toDto(MediaEntity entity) {
        boolean inUse = mediaMapper.countReferences(entity.getId()) > 0;
        return new MediaDto(
                entity.getId(),
                entity.getUrl(),
                entity.getAltText(),
                entity.getMimeType(),
                entity.getFileSize() != null ? entity.getFileSize() : 0L,
                entity.getCreatedAt(),
                inUse
        );
    }

    private void deleteFileQuietly(String publicUrl) {
        if (publicUrl == null || !publicUrl.startsWith("/uploads/")) {
            return;
        }
        String filename = publicUrl.substring("/uploads/".length());
        if (filename.contains("..")) {
            return;
        }
        try {
            Path file = uploadRoot.resolve(filename).normalize();
            if (file.startsWith(uploadRoot)) {
                Files.deleteIfExists(file);
            }
        } catch (IOException ignored) {
            // DB record is removed; orphaned files can be cleaned manually.
        }
    }

    private static String normalizeExtension(String original) {
        if (original == null || !original.contains(".")) {
            return "";
        }
        String ext = original.substring(original.lastIndexOf('.')).toLowerCase(Locale.ROOT);
        if (ext.length() > 12) {
            return "";
        }
        return ext;
    }

    private static String extensionFromContentType(String contentType) {
        if (contentType == null) {
            return "";
        }
        return switch (contentType.toLowerCase(Locale.ROOT)) {
            case "image/jpeg" -> ".jpg";
            case "image/png" -> ".png";
            case "image/gif" -> ".gif";
            case "image/webp" -> ".webp";
            case "image/svg+xml" -> ".svg";
            case "image/avif" -> ".avif";
            default -> "";
        };
    }

    private static String resolveMimeType(String contentType, String ext) {
        if (contentType != null && contentType.startsWith("image/")) {
            return contentType;
        }
        return switch (ext) {
            case ".jpg", ".jpeg" -> "image/jpeg";
            case ".png" -> "image/png";
            case ".gif" -> "image/gif";
            case ".webp" -> "image/webp";
            case ".svg" -> "image/svg+xml";
            case ".avif" -> "image/avif";
            default -> "application/octet-stream";
        };
    }

    private static String buildStorageFilename(String purpose, String ext) {
        String safePurpose = sanitizePurpose(purpose);
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        if (safePurpose != null) {
            return safePurpose + "-" + suffix + ext;
        }
        return UUID.randomUUID() + ext;
    }

    private static String sanitizePurpose(String purpose) {
        if (purpose == null || purpose.isBlank()) {
            return null;
        }
        String normalized = purpose.trim().toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-+|-+$", "");
        if (normalized.isBlank() || normalized.length() > 48) {
            return null;
        }
        return normalized;
    }

    private BusinessException notFound() {
        return new BusinessException("MEDIA_NOT_FOUND", "媒体文件不存在", HttpStatus.NOT_FOUND);
    }

    public record MediaListResult(List<MediaDto> items, PageMeta meta) {
    }
}
