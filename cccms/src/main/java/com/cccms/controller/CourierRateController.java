package com.cccms.controller;

import com.cccms.config.CourierRatesConfig;
import com.cccms.dto.CourierRateRequest;
import com.cccms.dto.CourierRateResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/courier-rates")
@RequiredArgsConstructor
@Tag(name = "Courier Rate Configuration", description = "Manage courier pricing and dispatch configuration")
public class CourierRateController {

    private final CourierRatesConfig ratesConfig;

    @GetMapping
    @Operation(
            summary = "Get current courier rates configuration",
            description = "Retrieve all current courier rates and configuration parameters"
    )
    @ApiResponse(responseCode = "200", description = "Rates retrieved successfully")
    public ResponseEntity<CourierRateResponse> getCurrentRates() {
        CourierRateResponse response = CourierRateResponse.builder()
                .baseRatePerCubicMeter(ratesConfig.getBaseRatePerCubicMeter())
                .baseDistanceKm(ratesConfig.getBaseDistanceKm())
                .distanceSurchargePercent(ratesConfig.getDistanceSurchargePercent())
                .extraDistanceStepKm(ratesConfig.getExtraDistanceStepKm())
                .baseWeightPerCubicMeter(ratesConfig.getBaseWeightPerCubicMeter())
                .weightSurchargePercent(ratesConfig.getWeightSurchargePercent())
                .extraWeightStepKg(ratesConfig.getExtraWeightStepKg())
                .smallArticleRatePer100Grams(ratesConfig.getSmallArticleRatePer100Grams())
                .autoDispatchVolumeThreshold(ratesConfig.getAutoDispatchVolumeThreshold())
                .maxWaitingDays(ratesConfig.getMaxWaitingDays())
                .minTruckLoadFactor(ratesConfig.getMinTruckLoadFactor())
                .build();

        return ResponseEntity.ok(response);
    }

    @PutMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "Update courier rates configuration",
            description = "Update all or some courier rates and configuration parameters. Requires ADMIN role."
    )
    @ApiResponse(responseCode = "200", description = "Rates updated successfully")
    @ApiResponse(responseCode = "403", description = "Access denied - requires ADMIN role")
    public ResponseEntity<CourierRateResponse> updateRates(
            @RequestBody CourierRateRequest request) {

        // Update only non-null fields
        if (request.getBaseRatePerCubicMeter() != null) {
            ratesConfig.setBaseRatePerCubicMeter(request.getBaseRatePerCubicMeter());
        }
        if (request.getBaseDistanceKm() != null) {
            ratesConfig.setBaseDistanceKm(request.getBaseDistanceKm());
        }
        if (request.getDistanceSurchargePercent() != null) {
            ratesConfig.setDistanceSurchargePercent(request.getDistanceSurchargePercent());
        }
        if (request.getExtraDistanceStepKm() != null) {
            ratesConfig.setExtraDistanceStepKm(request.getExtraDistanceStepKm());
        }
        if (request.getBaseWeightPerCubicMeter() != null) {
            ratesConfig.setBaseWeightPerCubicMeter(request.getBaseWeightPerCubicMeter());
        }
        if (request.getWeightSurchargePercent() != null) {
            ratesConfig.setWeightSurchargePercent(request.getWeightSurchargePercent());
        }
        if (request.getExtraWeightStepKg() != null) {
            ratesConfig.setExtraWeightStepKg(request.getExtraWeightStepKg());
        }
        if (request.getSmallArticleRatePer100Grams() != null) {
            ratesConfig.setSmallArticleRatePer100Grams(request.getSmallArticleRatePer100Grams());
        }
        if (request.getAutoDispatchVolumeThreshold() != null) {
            ratesConfig.setAutoDispatchVolumeThreshold(request.getAutoDispatchVolumeThreshold());
        }
        if (request.getMaxWaitingDays() != null) {
            ratesConfig.setMaxWaitingDays(request.getMaxWaitingDays());
        }
        if (request.getMinTruckLoadFactor() != null) {
            ratesConfig.setMinTruckLoadFactor(request.getMinTruckLoadFactor());
        }

        CourierRateResponse response = CourierRateResponse.builder()
                .baseRatePerCubicMeter(ratesConfig.getBaseRatePerCubicMeter())
                .baseDistanceKm(ratesConfig.getBaseDistanceKm())
                .distanceSurchargePercent(ratesConfig.getDistanceSurchargePercent())
                .extraDistanceStepKm(ratesConfig.getExtraDistanceStepKm())
                .baseWeightPerCubicMeter(ratesConfig.getBaseWeightPerCubicMeter())
                .weightSurchargePercent(ratesConfig.getWeightSurchargePercent())
                .extraWeightStepKg(ratesConfig.getExtraWeightStepKg())
                .smallArticleRatePer100Grams(ratesConfig.getSmallArticleRatePer100Grams())
                .autoDispatchVolumeThreshold(ratesConfig.getAutoDispatchVolumeThreshold())
                .maxWaitingDays(ratesConfig.getMaxWaitingDays())
                .minTruckLoadFactor(ratesConfig.getMinTruckLoadFactor())
                .message("Courier rates updated successfully")
                .build();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/base-rate")
    @Operation(summary = "Get base rate per cubic meter")
    public ResponseEntity<Double> getBaseRate() {
        return ResponseEntity.ok(ratesConfig.getBaseRatePerCubicMeter());
    }

    @GetMapping("/dispatch-threshold")
    @Operation(summary = "Get auto-dispatch volume threshold")
    public ResponseEntity<Double> getDispatchThreshold() {
        return ResponseEntity.ok(ratesConfig.getAutoDispatchVolumeThreshold());
    }

    @GetMapping("/truck-load-factor")
    @Operation(summary = "Get minimum truck load factor percentage")
    public ResponseEntity<Double> getTruckLoadFactor() {
        return ResponseEntity.ok(ratesConfig.getMinTruckLoadFactor());
    }

    @GetMapping("/max-waiting-days")
    @Operation(summary = "Get maximum consignment waiting period in days")
    public ResponseEntity<Integer> getMaxWaitingDays() {
        return ResponseEntity.ok(ratesConfig.getMaxWaitingDays());
    }
}
