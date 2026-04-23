package com.cccms.controller;

import com.cccms.dto.PaySlipResponse;
import com.cccms.service.PayrollService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.YearMonth;
import java.util.List;

@RestController
@RequestMapping("/api/payroll")
@RequiredArgsConstructor
public class PayrollController {

    private final PayrollService payrollService;

    /**
     * Generate pay slips for all employees at a branch for a given month.
     * Month format: yyyy-MM (e.g. 2026-04)
     */
    @PostMapping("/generate")
    public ResponseEntity<List<PaySlipResponse>> generatePaySlips(
            @RequestParam Long branchId,
            @RequestParam String month) {
        YearMonth yearMonth = YearMonth.parse(month);
        List<PaySlipResponse> paySlips = payrollService.generatePaySlips(branchId, yearMonth);
        return ResponseEntity.ok(paySlips);
    }

    /**
     * Credit salaries to bank accounts for a given month.
     */
    @PostMapping("/credit")
    public ResponseEntity<String> creditSalaries(@RequestParam String month) {
        YearMonth yearMonth = YearMonth.parse(month);
        int count = payrollService.creditSalaries(yearMonth);
        return ResponseEntity.ok("Credited salaries for " + count + " employees");
    }

    @GetMapping("/branch/{branchId}")
    public ResponseEntity<List<PaySlipResponse>> getByBranch(
            @PathVariable Long branchId,
            @RequestParam String month) {
        YearMonth yearMonth = YearMonth.parse(month);
        return ResponseEntity.ok(payrollService.getPaySlipsByBranchAndMonth(branchId, yearMonth));
    }

    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<List<PaySlipResponse>> getByEmployee(@PathVariable Long employeeId) {
        return ResponseEntity.ok(payrollService.getPaySlipsByEmployee(employeeId));
    }
}
