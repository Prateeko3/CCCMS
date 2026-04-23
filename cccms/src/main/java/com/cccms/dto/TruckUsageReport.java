package com.cccms.dto;

import lombok.*;

import java.time.LocalDate;
import java.util.List;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class TruckUsageReport {

    private LocalDate fromDate;
    private LocalDate toDate;

    // Overall fleet stats
    private Double overallAverageLoadFactor;
    private Double overallTotalKmCovered;
    private Integer totalTrips;
    private Double averageIdleTimeHours;

    private List<TruckUsageDetail> truckDetails;

    @Getter @Setter
    @NoArgsConstructor @AllArgsConstructor
    @Builder
    public static class TruckUsageDetail {
        private Long truckId;
        private String registrationNumber;
        private Double capacityCubicMeters;
        private Double averageLoadFactor;
        private Double totalKmCovered;
        private Integer numberOfTrips;
        private Double idleTimeHours;
        private String currentStatus;
        private String currentBranchCity;
    }
}
