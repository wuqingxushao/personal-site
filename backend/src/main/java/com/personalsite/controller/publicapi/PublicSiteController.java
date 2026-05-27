package com.personalsite.controller.publicapi;

import com.personalsite.common.ApiResponse;
import com.personalsite.service.PublicContentService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/public")
public class PublicSiteController {

    private final PublicContentService publicContentService;

    public PublicSiteController(PublicContentService publicContentService) {
        this.publicContentService = publicContentService;
    }

    @GetMapping("/site")
    public ApiResponse<?> site() {
        return ApiResponse.ok(publicContentService.getSite());
    }

    @GetMapping("/about")
    public ApiResponse<?> about() {
        return ApiResponse.ok(publicContentService.getAbout());
    }
}
