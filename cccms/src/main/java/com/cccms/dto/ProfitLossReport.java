package com.cccms.dto;

import lombok.*;

import java.time.LocalDate;
import java.util.List;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class ProfitLossReport {

    private LocalDate fromDate;
    private LocalDate toDate;

    private Double totalRevenue;
    private Double totalExpenses;
    private Double netProfitOrLoss;

    // Expense breakdown
    private Double staffSalaries;
    private Double branchRentals;
    private Double truckFuel;
    private Double truckRepairs;
    private Double newBranchSetup;
    private Double newTruckPurchases;
    private Double otherExpenses;

    // Revenue breakdown
    private Double consignmentCharges;
    private Double otherIncome;

    private List<BranchSummary> branchSummaries;

    @Getter @Setter
    @NoArgsConstructor @AllArgsConstructor
    @Builder
    public static class BranchSummary {
        private Long branchId;
        private String branchCity;
        private Double revenue;
        private Double expenses;
        private Double profitOrLoss;
        private Long consignmentsHandled;
    }
}
