package com.matvekan.afishaby.web;

import com.matvekan.afishaby.common.api.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RbacProbeController {

    @GetMapping("/api/v1/admin/ping")
    public ApiResponse<String> adminPing() {
        return ApiResponse.of("Admin endpoint available", "ok");
    }

    @GetMapping("/api/v1/organizer/ping")
    public ApiResponse<String> organizerPing() {
        return ApiResponse.of("Organizer endpoint available", "ok");
    }

    @GetMapping("/api/v1/protected/ping")
    public ApiResponse<String> protectedPing() {
        return ApiResponse.of("Authenticated endpoint available", "ok");
    }
}
