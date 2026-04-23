package com.cccms.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "courier.rates")
@Getter @Setter
public class CourierRatesConfig {

    // Base rate per cubic meter for distances up to baseDistanceKm
    private double baseRatePerCubicMeter = 5000.0;

    // Base distance threshold in km
    private double baseDistanceKm = 500.0;

    // Additional percentage for every extraDistanceStepKm beyond base distance
    private double distanceSurchargePercent = 10.0;
    private double extraDistanceStepKm = 100.0;

    // Weight surcharge: additional percentage for every extraWeightStepKg above baseWeightPerCubicMeter
    private double baseWeightPerCubicMeter = 100.0;
    private double weightSurchargePercent = 10.0;
    private double extraWeightStepKg = 20.0;

    // Small articles rate per 100 grams
    private double smallArticleRatePer100Grams = 50.0;

    // Auto dispatch volume threshold in cubic meters
    private double autoDispatchVolumeThreshold = 500.0;

    // Max days before auto-forwarding a consignment
    private int maxWaitingDays = 3;

    // Minimum truck load factor (percentage) before a truck can depart
    private double minTruckLoadFactor = 80.0;
}
