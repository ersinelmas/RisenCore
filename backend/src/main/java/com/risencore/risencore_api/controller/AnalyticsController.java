package com.risencore.risencore_api.controller;

import com.risencore.risencore_api.dto.WeeklyInsightsDTO;
import com.risencore.risencore_api.service.AnalyticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/analytics")
@RequiredArgsConstructor
@Tag(
        name = "Analytics",
        description = "Endpoints for local weekly productivity and wellness insights")
@SecurityRequirement(name = "bearerAuth")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    @Operation(
            summary = "Generate Weekly Insights",
            description =
                    "Computes deterministic weekly metrics, scores, and rule-based highlights"
                            + " locally without external AI dependencies.",
            responses = {
                @ApiResponse(
                        responseCode = "200",
                        description = "Successfully computed weekly insights.")
            })
    @GetMapping("/weekly-review")
    public ResponseEntity<WeeklyInsightsDTO> getWeeklyReview() {
        return ResponseEntity.ok(analyticsService.generateWeeklyReview());
    }
}
