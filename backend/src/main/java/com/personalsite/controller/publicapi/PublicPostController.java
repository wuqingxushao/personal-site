package com.personalsite.controller.publicapi;

import com.personalsite.common.ApiResponse;
import com.personalsite.domain.dto.ViewCountResponse;
import com.personalsite.service.PublicContentService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/public")
public class PublicPostController {

    private final PublicContentService publicContentService;

    public PublicPostController(PublicContentService publicContentService) {
        this.publicContentService = publicContentService;
    }

    @GetMapping("/posts")
    public ApiResponse<?> list(
            @RequestParam(required = false) Long page,
            @RequestParam(required = false) Long size
    ) {
        if (page != null && size != null) {
            var result = publicContentService.listPostsPaged(page, size);
            return ApiResponse.ok(result.items(), result.meta());
        }
        return ApiResponse.ok(publicContentService.listPosts());
    }

    @GetMapping("/posts/{slug}")
    public ApiResponse<?> detail(@PathVariable String slug) {
        return ApiResponse.ok(publicContentService.getPost(slug));
    }

    @PostMapping("/posts/{slug}/view")
    public ApiResponse<ViewCountResponse> viewPost(@PathVariable String slug) {
        return ApiResponse.ok(publicContentService.incrementPostViews(slug));
    }
}
