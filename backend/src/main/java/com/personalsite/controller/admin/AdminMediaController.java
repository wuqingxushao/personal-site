package com.personalsite.controller.admin;

import com.personalsite.common.ApiResponse;
import com.personalsite.domain.dto.MediaUpdateRequest;
import com.personalsite.service.MediaService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/admin/media")
public class AdminMediaController {

    private final MediaService mediaService;

    public AdminMediaController(MediaService mediaService) {
        this.mediaService = mediaService;
    }

    @GetMapping
    public ApiResponse<?> list(
            @RequestParam(required = false) Long page,
            @RequestParam(required = false) Long size,
            @RequestParam(required = false) String mimeType
    ) {
        var result = mediaService.list(page, size, mimeType);
        if (result.meta() != null) {
            return ApiResponse.ok(result.items(), result.meta());
        }
        return ApiResponse.ok(result.items());
    }

    @GetMapping("/{id}")
    public ApiResponse<?> get(@PathVariable Long id) {
        return ApiResponse.ok(mediaService.get(id));
    }

    @PostMapping("/upload")
    public ApiResponse<?> upload(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "purpose", required = false) String purpose
    ) {
        return ApiResponse.ok(mediaService.upload(file, purpose));
    }

    @PatchMapping("/{id}")
    public ApiResponse<?> update(@PathVariable Long id, @RequestBody MediaUpdateRequest request) {
        return ApiResponse.ok(mediaService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<?> delete(@PathVariable Long id) {
        mediaService.delete(id);
        return ApiResponse.ok(null);
    }
}
