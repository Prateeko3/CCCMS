package com.cccms.service;

import com.cccms.dto.*;
import com.cccms.model.*;
import com.cccms.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final PaymentRepository paymentRepository;
    private final ConsignmentRepository consignmentRepository;
    private final TruckRepository truckRepository;
    private final TripLogRepository tripLogRepository;
    private final BranchRepository branchRepository;

    /**
     * Consolidated Profit & Loss report with branch-wise breakdown.
     */
    public ProfitLossReport generateProfitLossReport(LocalDate from, LocalDate to) {
        Double totalRevenue = paymentRepository.getTotalReceipts(from, to);
        Double totalExpenses = paymentRepository.getTotalExpenses(from, to);

        // Category-wise breakdown
        Double staffSalaries = paymentRepository.getTotalByCategory(PaymentCategory.STAFF_SALARY, from, to);
        Double branchRentals = paymentRepository.getTotalByCategory(PaymentCategory.BRANCH_RENTAL, from, to);
        Double truckFuel = paymentRepository.getTotalByCategory(PaymentCategory.TRUCK_FUEL, from, to);
        Double truckRepairs = paymentRepository.getTotalByCategory(PaymentCategory.TRUCK_REPAIR, from, to);
        Double newBranch = paymentRepository.getTotalByCategory(PaymentCategory.NEW_BRANCH_SETUP, from, to);
        Double newTruck = paymentRepository.getTotalByCategory(PaymentCategory.NEW_TRUCK_PURCHASE, from, to);
        Double otherExpenses = paymentRepository.getTotalByCategory(PaymentCategory.OTHER_EXPENSE, from, to);
        Double consignmentCharges = paymentRepository.getTotalByCategory(PaymentCategory.CONSIGNMENT_CHARGE, from, to);
        Double otherIncome = paymentRepository.getTotalByCategory(PaymentCategory.OTHER_INCOME, from, to);

        // Branch-wise summary
        List<Branch> branches = branchRepository.findAll();
        List<ProfitLossReport.BranchSummary> branchSummaries = new ArrayList<>();

        for (Branch branch : branches) {
            Double branchRevenue = paymentRepository.getBranchRevenue(branch.getId(), from, to);
            Double branchExpenses = paymentRepository.getBranchExpenses(branch.getId(), from, to);

            // Count consignments handled by this branch
            long consignmentsHandled = consignmentRepository.findAll().stream()
                    .filter(c -> c.getSourceBranch().getId().equals(branch.getId())
                            && c.getBookedAt() != null
                            && !c.getBookedAt().toLocalDate().isBefore(from)
                            && !c.getBookedAt().toLocalDate().isAfter(to))
                    .count();

            branchSummaries.add(ProfitLossReport.BranchSummary.builder()
                    .branchId(branch.getId())
                    .branchCity(branch.getCity())
                    .revenue(branchRevenue)
                    .expenses(branchExpenses)
                    .profitOrLoss(branchRevenue - branchExpenses)
                    .consignmentsHandled(consignmentsHandled)
                    .build());
        }

        return ProfitLossReport.builder()
                .fromDate(from)
                .toDate(to)
                .totalRevenue(totalRevenue)
                .totalExpenses(totalExpenses)
                .netProfitOrLoss(totalRevenue - totalExpenses)
                .staffSalaries(staffSalaries)
                .branchRentals(branchRentals)
                .truckFuel(truckFuel)
                .truckRepairs(truckRepairs)
                .newBranchSetup(newBranch)
                .newTruckPurchases(newTruck)
                .otherExpenses(otherExpenses)
                .consignmentCharges(consignmentCharges)
                .otherIncome(otherIncome)
                .branchSummaries(branchSummaries)
                .build();
    }

    /**
     * Truck usage report: load factor, km covered, idle time over a period.
     */
    public TruckUsageReport generateTruckUsageReport(LocalDate from, LocalDate to) {
        LocalDateTime fromTime = from.atStartOfDay();
        LocalDateTime toTime = to.atTime(23, 59, 59);

        List<Truck> trucks = truckRepository.findAll();
        List<TruckUsageReport.TruckUsageDetail> details = new ArrayList<>();

        double totalLoadFactor = 0;
        double totalKm = 0;
        int totalTrips = 0;
        double totalIdleHours = 0;
        int truckCount = 0;

        for (Truck truck : trucks) {
            List<TripLog> trips = tripLogRepository.findByTruckIdAndDepartureTimeBetween(
                    truck.getId(), fromTime, toTime);

            double truckKm = trips.stream()
                    .mapToDouble(t -> t.getDistanceKm() != null ? t.getDistanceKm() : 0)
                    .sum();

            // Average load factor = average (loadVolume / capacity) across trips
            double avgLoadFactor = 0;
            if (!trips.isEmpty()) {
                avgLoadFactor = trips.stream()
                        .mapToDouble(t -> {
                            double load = t.getLoadVolumeCubicMeters() != null ? t.getLoadVolumeCubicMeters() : 0;
                            return (load / truck.getCapacityCubicMeters()) * 100;
                        })
                        .average()
                        .orElse(0);
            }

            // Idle time: total period minus time in transit
            double totalPeriodHours = Duration.between(fromTime, toTime).toHours();
            double transitHours = trips.stream()
                    .mapToDouble(t -> {
                        LocalDateTime arrival = t.getArrivalTime() != null ? t.getArrivalTime() : toTime;
                        return Duration.between(t.getDepartureTime(), arrival).toHours();
                    })
                    .sum();
            double idleHours = Math.max(0, totalPeriodHours - transitHours);

            details.add(TruckUsageReport.TruckUsageDetail.builder()
                    .truckId(truck.getId())
                    .registrationNumber(truck.getRegistrationNumber())
                    .capacityCubicMeters(truck.getCapacityCubicMeters())
                    .averageLoadFactor(Math.round(avgLoadFactor * 100.0) / 100.0)
                    .totalKmCovered(truckKm)
                    .numberOfTrips(trips.size())
                    .idleTimeHours(Math.round(idleHours * 100.0) / 100.0)
                    .currentStatus(truck.getStatus().name())
                    .currentBranchCity(truck.getCurrentBranch() != null ? truck.getCurrentBranch().getCity() : "In Transit")
                    .build());

            totalLoadFactor += avgLoadFactor;
            totalKm += truckKm;
            totalTrips += trips.size();
            totalIdleHours += idleHours;
            truckCount++;
        }

        return TruckUsageReport.builder()
                .fromDate(from)
                .toDate(to)
                .overallAverageLoadFactor(truckCount > 0
                        ? Math.round((totalLoadFactor / truckCount) * 100.0) / 100.0 : 0)
                .overallTotalKmCovered(totalKm)
                .totalTrips(totalTrips)
                .averageIdleTimeHours(truckCount > 0
                        ? Math.round((totalIdleHours / truckCount) * 100.0) / 100.0 : 0)
                .truckDetails(details)
                .build();
    }

    /**
     * Consignment statistics: volume transported, revenue, average waiting time,
     * per source-destination pair.
     */
    public ConsignmentStatsReport generateConsignmentStatsReport(LocalDate from, LocalDate to) {
        List<Consignment> allConsignments = consignmentRepository.findAll().stream()
                .filter(c -> c.getBookedAt() != null
                        && !c.getBookedAt().toLocalDate().isBefore(from)
                        && !c.getBookedAt().toLocalDate().isAfter(to))
                .collect(Collectors.toList());

        long totalCount = allConsignments.size();
        double totalVolume = allConsignments.stream()
                .mapToDouble(c -> c.getVolumeCubicMeters() != null ? c.getVolumeCubicMeters() : 0)
                .sum();
        double totalRevenue = allConsignments.stream()
                .mapToDouble(Consignment::getCharge)
                .sum();

        // Average waiting time (time between booking and dispatch)
        double avgWaitingHours = allConsignments.stream()
                .filter(c -> c.getDispatchedAt() != null)
                .mapToDouble(c -> Duration.between(c.getBookedAt(), c.getDispatchedAt()).toHours())
                .average()
                .orElse(0);

        // Group by source-destination pair
        Map<String, List<Consignment>> grouped = allConsignments.stream()
                .collect(Collectors.groupingBy(c ->
                        c.getSourceBranch().getId() + "-" + c.getDestinationBranch().getId()));

        List<ConsignmentStatsReport.RouteSummary> routeSummaries = new ArrayList<>();

        for (Map.Entry<String, List<Consignment>> entry : grouped.entrySet()) {
            List<Consignment> routeConsignments = entry.getValue();
            Consignment sample = routeConsignments.get(0);

            double routeVolume = routeConsignments.stream()
                    .mapToDouble(c -> c.getVolumeCubicMeters() != null ? c.getVolumeCubicMeters() : 0)
                    .sum();
            double routeRevenue = routeConsignments.stream()
                    .mapToDouble(Consignment::getCharge)
                    .sum();
            double routeAvgWait = routeConsignments.stream()
                    .filter(c -> c.getDispatchedAt() != null)
                    .mapToDouble(c -> Duration.between(c.getBookedAt(), c.getDispatchedAt()).toHours())
                    .average()
                    .orElse(0);

            routeSummaries.add(ConsignmentStatsReport.RouteSummary.builder()
                    .sourceCity(sample.getSourceBranch().getCity())
                    .destinationCity(sample.getDestinationBranch().getCity())
                    .consignmentCount((long) routeConsignments.size())
                    .totalVolume(routeVolume)
                    .revenue(routeRevenue)
                    .averageWaitingTimeHours(Math.round(routeAvgWait * 100.0) / 100.0)
                    .build());
        }

        return ConsignmentStatsReport.builder()
                .fromDate(from)
                .toDate(to)
                .totalConsignments(totalCount)
                .totalVolumeTransported(totalVolume)
                .totalRevenue(totalRevenue)
                .averageWaitingTimeHours(Math.round(avgWaitingHours * 100.0) / 100.0)
                .routeSummaries(routeSummaries)
                .build();
    }

    /**
     * Revenue and volume between two specific branches.
     */
    public ConsignmentStatsReport.RouteSummary getRouteSummary(
            Long sourceBranchId, Long destBranchId, LocalDate from, LocalDate to) {
        List<Consignment> routeConsignments = consignmentRepository
                .findBySourceBranchIdAndDestinationBranchId(sourceBranchId, destBranchId).stream()
                .filter(c -> c.getBookedAt() != null
                        && !c.getBookedAt().toLocalDate().isBefore(from)
                        && !c.getBookedAt().toLocalDate().isAfter(to))
                .collect(Collectors.toList());

        if (routeConsignments.isEmpty()) {
            Branch source = branchRepository.findById(sourceBranchId).orElse(null);
            Branch dest = branchRepository.findById(destBranchId).orElse(null);
            return ConsignmentStatsReport.RouteSummary.builder()
                    .sourceCity(source != null ? source.getCity() : "Unknown")
                    .destinationCity(dest != null ? dest.getCity() : "Unknown")
                    .consignmentCount(0L)
                    .totalVolume(0.0)
                    .revenue(0.0)
                    .averageWaitingTimeHours(0.0)
                    .build();
        }

        Consignment sample = routeConsignments.get(0);
        double volume = routeConsignments.stream()
                .mapToDouble(c -> c.getVolumeCubicMeters() != null ? c.getVolumeCubicMeters() : 0)
                .sum();
        double revenue = routeConsignments.stream()
                .mapToDouble(Consignment::getCharge)
                .sum();
        double avgWait = routeConsignments.stream()
                .filter(c -> c.getDispatchedAt() != null)
                .mapToDouble(c -> Duration.between(c.getBookedAt(), c.getDispatchedAt()).toHours())
                .average()
                .orElse(0);

        return ConsignmentStatsReport.RouteSummary.builder()
                .sourceCity(sample.getSourceBranch().getCity())
                .destinationCity(sample.getDestinationBranch().getCity())
                .consignmentCount((long) routeConsignments.size())
                .totalVolume(volume)
                .revenue(revenue)
                .averageWaitingTimeHours(Math.round(avgWait * 100.0) / 100.0)
                .build();
    }
}
