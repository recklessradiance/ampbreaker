package com.rockstarpainkiller.ampbreaker.controller;

import com.rockstarpainkiller.ampbreaker.model.SurvivalGuide;
import com.rockstarpainkiller.ampbreaker.model.SurvivalRequest;
import com.rockstarpainkiller.ampbreaker.service.AdhrustadevathaService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/survival")
@CrossOrigin(origins = "*")
public class SurvivalController {

    private static final Logger log = LoggerFactory.getLogger(SurvivalController.class);

    private final AdhrustadevathaService adhrustadevathaService;
    private final RateLimiter rateLimiter;

    public SurvivalController(AdhrustadevathaService adhrustadevathaService, RateLimiter rateLimiter) {
        this.adhrustadevathaService = adhrustadevathaService;
        this.rateLimiter = rateLimiter;
    }

    @PostMapping("/generate")
    public ResponseEntity<SurvivalGuide> generateGuide(
            @Valid @RequestBody SurvivalRequest request,
            @RequestHeader(value = "X-Provider", required = false) String provider,
            @RequestHeader(value = "X-API-Key", required = false) String customApiKey,
            @RequestHeader(value = "X-Model", required = false) String customModel,
            @RequestHeader(value = "X-Language", required = false) String language,
            HttpServletRequest httpRequest) {
        if (!rateLimiter.tryAcquire(clientId(httpRequest))) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).build();
        }
        log.info("Received request to generate survival guide. Provider: {}, CustomKey: {}, Language: {}",
                provider, (customApiKey != null && !customApiKey.isEmpty()) ? "PRESENT" : "ABSENT", language);

        try {
            SurvivalGuide guide = adhrustadevathaService.generateSurvivalGuide(request, provider, customApiKey, customModel, language);
            return ResponseEntity.ok(guide);
        } catch (Exception e) {
            log.error("Failed to generate survival guide", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    // Render puts the caller's address first in X-Forwarded-For.
    private static String clientId(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
