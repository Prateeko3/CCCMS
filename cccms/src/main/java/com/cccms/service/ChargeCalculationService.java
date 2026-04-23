package com.cccms.service;

import com.cccms.config.CourierRatesConfig;
import com.cccms.model.ConsignmentType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ChargeCalculationService {

    private final CourierRatesConfig ratesConfig;

    public double calculateCharge(ConsignmentType type, Double volumeCubicMeters,
                                   Double weight, double distanceKm) {
        if (type == ConsignmentType.SMALL_ARTICLE) {
            return calculateSmallArticleCharge(weight);
        }
        return calculateParcelCharge(volumeCubicMeters, weight, distanceKm);
    }

    /**
     * Small articles: Rs. 50 per 100 gms.
     * Weight is provided in grams.
     */
    private double calculateSmallArticleCharge(double weightInGrams) {
        double units = Math.ceil(weightInGrams / 100.0);
        return units * ratesConfig.getSmallArticleRatePer100Grams();
    }

    /**
     * Parcel charge calculation:
     * 1. Base: Rs. 5000 per cubic meter for distances <= 500 km
     * 2. Distance surcharge: +10% for every 100 km (or part) beyond 500 km
     * 3. Weight surcharge: +10% for every 20 kg/m³ above 100 kg/m³
     */
    private double calculateParcelCharge(double volumeCubicMeters, double weightPerCubicMeter,
                                          double distanceKm) {
        // Step 1: Base charge
        double baseCharge = volumeCubicMeters * ratesConfig.getBaseRatePerCubicMeter();

        // Step 2: Distance surcharge
        double distanceSurcharge = 0;
        if (distanceKm > ratesConfig.getBaseDistanceKm()) {
            double extraDistance = distanceKm - ratesConfig.getBaseDistanceKm();
            int extraSteps = (int) Math.ceil(extraDistance / ratesConfig.getExtraDistanceStepKm());
            distanceSurcharge = baseCharge * (extraSteps * ratesConfig.getDistanceSurchargePercent() / 100.0);
        }

        double chargeAfterDistance = baseCharge + distanceSurcharge;

        // Step 3: Weight surcharge
        double weightSurcharge = 0;
        if (weightPerCubicMeter > ratesConfig.getBaseWeightPerCubicMeter()) {
            double extraWeight = weightPerCubicMeter - ratesConfig.getBaseWeightPerCubicMeter();
            int extraSteps = (int) Math.ceil(extraWeight / ratesConfig.getExtraWeightStepKg());
            weightSurcharge = chargeAfterDistance * (extraSteps * ratesConfig.getWeightSurchargePercent() / 100.0);
        }

        return chargeAfterDistance + weightSurcharge;
    }
}
