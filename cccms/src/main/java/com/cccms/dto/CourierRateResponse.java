package com.cccms.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CourierRateResponse {
    private Double baseRatePerCubicMeter;
    private Double baseDistanceKm;
    private Double distanceSurchargePercent;
    private Double extraDistanceStepKm;
    private Double baseWeightPerCubicMeter;
    private Double weightSurchargePercent;
    private Double extraWeightStepKg;
    private Double smallArticleRatePer100Grams;
    private Double autoDispatchVolumeThreshold;
    private Integer maxWaitingDays;
    private Double minTruckLoadFactor;
    private String message;
}
