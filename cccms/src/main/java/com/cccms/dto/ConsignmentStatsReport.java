package com.cccms.dto;

import lombok.*;

import java.time.LocalDate;
import java.util.List;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class ConsignmentStatsReport {

    private LocalDate fromDate;
    private LocalDate toDate;

    private Long totalConsignments;
    private Double totalVolumeTransported;
    private Double totalRevenue;
    private Double averageWaitingTimeHours;

    private List<RouteSummary> routeSummaries;

    @Getter @Setter
    @NoArgsConstructor @AllArgsConstructor
    @Builder
    public static class RouteSummary {
        private String sourceCity;
        private String destinationCity;
        private Long consignmentCount;
        private Double totalVolume;
        private Double revenue;
        private Double averageWaitingTimeHours;
    }
}
