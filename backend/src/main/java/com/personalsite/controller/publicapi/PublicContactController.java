package com.personalsite.controller.publicapi;

import com.personalsite.common.ApiResponse;
import com.personalsite.domain.dto.ContactRequest;
import com.personalsite.service.ContactService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/public")
public class PublicContactController {

    private final ContactService contactService;

    public PublicContactController(ContactService contactService) {
        this.contactService = contactService;
    }

    @PostMapping("/contact")
    public ApiResponse<?> submit(@Valid @RequestBody ContactRequest request, HttpServletRequest httpRequest) {
        return ApiResponse.ok(contactService.submit(request, httpRequest));
    }
}
