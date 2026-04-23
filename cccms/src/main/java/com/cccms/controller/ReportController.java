package com.cccms.controller;

import com.cccms.dto.*;
import com.cccms.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    /**
     * Consolidated Profit & Loss report with branch-wise breakdown.
     */
    @GetMapping("/profit-loss")
    public ResponseEntity<ProfitLossReport> profitLossReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return ResponseEntity.ok(reportService.generateProfitLossReport(from, to));
    }

    /**
     * Truck usage: load factor, km covered, idle time (overall + per truck).
     */
    @GetMapping("/truck-usage")
    public ResponseEntity<TruckUsageReport> truckUsageReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return ResponseEntity.ok(reportService.generateTruckUsageReport(from, to));
    }

    /**
     * Consignment stats: volume, revenue, avg waiting time (overall + per route).
     */
    @GetMapping("/consignment-stats")
    public ResponseEntity<ConsignmentStatsReport> consignmentStatsReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return ResponseEntity.ok(reportService.generateConsignmentStatsReport(from, to));
    }

    /**
     * Volume of consignments between two specific branches + revenue.
     */
    @GetMapping("/route-summary")
    public ResponseEntity<ConsignmentStatsReport.RouteSummary> routeSummary(
            @RequestParam Long sourceBranchId,
            @RequestParam Long destBranchId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return ResponseEntity.ok(reportService.getRouteSummary(sourceBranchId, destBranchId, from, to));
    }
}
