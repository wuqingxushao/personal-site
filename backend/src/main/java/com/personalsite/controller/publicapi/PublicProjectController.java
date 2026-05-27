package com.personalsite.controller.publicapi;

import com.personalsite.common.ApiResponse;
import com.personalsite.domain.dto.ViewCountResponse;
import com.personalsite.service.PublicContentService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/public")
public class PublicProjectController {

    private final PublicContentService publicContentService;

    public PublicProjectController(PublicContentService publicContentService) {
        this.publicContentService = publicContentService;
    }

    @GetMapping("/projects")
    public ApiResponse<?> list(
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Long page,
            @RequestParam(required = false) Long size
    ) {
        if (page != null && size != null) {
            var result = publicContentService.listProjectsPaged(type, page, size);
            return ApiResponse.ok(result.items(), result.meta());
        }
        return ApiResponse.ok(publicContentService.listProjects(type));
    }

    @GetMapping("/projects/{slug}")
    public ApiResponse<?> detail(
            @PathVariable String slug,
            @RequestParam(required = false) String type
    ) {
        return ApiResponse.ok(publicContentService.getProject(slug, type));
    }

    @GetMapping("/lab")
    public ApiResponse<?> lab(
            @RequestParam(required = false) Long page,
            @RequestParam(required = false) Long size
    ) {
        if (page != null && size != null) {
            var result = publicContentService.listProjectsPaged("lab", page, size);
            return ApiResponse.ok(result.items(), result.meta());
        }
        return ApiResponse.ok(publicContentService.listProjects("lab"));
    }

    @PostMapping("/projects/{slug}/view")
    public ApiResponse<ViewCountResponse> viewProject(
            @PathVariable String slug,
            @RequestParam(required = false) String type
    ) {
        return ApiResponse.ok(publicContentService.incrementProjectViews(slug, type));
    }
}
