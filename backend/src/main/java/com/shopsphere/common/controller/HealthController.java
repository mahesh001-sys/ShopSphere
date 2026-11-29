
package com.shopsphere.common.controller;

import com.shopsphere.common.ApiResponse;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class HealthController {

    @GetMapping("/health")
    public ApiResponse<Map<String, String>> checkHealth() {

        Map<String, String> data = new LinkedHashMap<>();

        data.put("application", "ShopSphere Backend");
        data.put("status", "UP");

        return ApiResponse.success(
                "ShopSphere API is running successfully!",
                data
        );
    }
}
