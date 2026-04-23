package com.cccms.service;

import com.cccms.dto.PaySlipResponse;
import com.cccms.model.*;
import com.cccms.repository.EmployeeRepository;
import com.cccms.repository.PaySlipRepository;
import com.cccms.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class PayrollService {

    private final EmployeeRepository employeeRepository;
    private final PaySlipRepository paySlipRepository;
    private final PaymentRepository paymentRepository;

    private static final DateTimeFormatter MONTH_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM");

    /**
     * Generate pay slips for all employees at a branch for a given month.
     */
    @Transactional
    public List<PaySlipResponse> generatePaySlips(Long branchId, YearMonth month) {
        String payMonth = month.format(MONTH_FORMAT);
        List<Employee> employees = employeeRepository.findByBranchIdAndIsActiveTrue(branchId);
        List<PaySlipResponse> responses = new ArrayList<>();

        for (Employee employee : employees) {
            // Skip if already generated
            if (paySlipRepository.findByEmployeeIdAndPayMonth(employee.getId(), payMonth).isPresent()) {
                log.info("Pay slip already generated for {} for month {}", employee.getEmployeeCode(), payMonth);
                continue;
            }

            PaySlip paySlip = createPaySlip(employee, payMonth);
            PaySlip saved = paySlipRepository.save(paySlip);
            responses.add(mapToResponse(saved));
        }

        return responses;
    }

    /**
     * Credit salaries for all uncredited pay slips of a given month.
     * In a real system, this would integrate with a banking API.
     */
    @Transactional
    public int creditSalaries(YearMonth month) {
        String payMonth = month.format(MONTH_FORMAT);
        List<PaySlip> uncredited = paySlipRepository.findByPayMonthAndIsCreditedFalse(payMonth);
        int count = 0;

        for (PaySlip paySlip : uncredited) {
            // Simulate bank transfer
            log.info("Crediting Rs. {} to account {} ({}) for employee {}",
                    paySlip.getNetSalary(),
                    paySlip.getBankAccountNumber(),
                    paySlip.getBankName(),
                    paySlip.getEmployee().getEmployeeCode());

            paySlip.setIsCredited(true);
            paySlip.setCreditedDate(LocalDate.now());
            paySlipRepository.save(paySlip);

            // Record as expense payment
            Payment salaryPayment = Payment.builder()
                    .type(PaymentType.EXPENSE)
                    .category(PaymentCategory.STAFF_SALARY)
                    .branch(paySlip.getBranch())
                    .amount(paySlip.getNetSalary())
                    .description("Salary for " + paySlip.getEmployee().getName()
                            + " (" + paySlip.getEmployee().getEmployeeCode() + ") - " + payMonth)
                    .date(LocalDate.now())
                    .referenceNumber(paySlip.getEmployee().getEmployeeCode() + "-" + payMonth)
                    .build();
            paymentRepository.save(salaryPayment);

            count++;
        }

        return count;
    }

    public List<PaySlipResponse> getPaySlipsByBranchAndMonth(Long branchId, YearMonth month) {
        String payMonth = month.format(MONTH_FORMAT);
        return paySlipRepository.findByBranchIdAndPayMonth(branchId, payMonth).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<PaySlipResponse> getPaySlipsByEmployee(Long employeeId) {
        return paySlipRepository.findByEmployeeId(employeeId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private PaySlip createPaySlip(Employee employee, String payMonth) {
        double basicPay = employee.getBasicPay();
        double hra = defaultZero(employee.getHouseRentAllowance());
        double da = defaultZero(employee.getDearnessAllowance());
        double ta = defaultZero(employee.getTravelAllowance());
        double ma = defaultZero(employee.getMedicalAllowance());

        double grossSalary = basicPay + hra + da + ta + ma;

        // Standard deductions
        double pf = basicPay * 0.12;           // 12% of basic
        double profTax = 200.0;                 // Fixed professional tax
        double incomeTax = grossSalary > 50000 ? grossSalary * 0.10 : 0; // Simplified 10% above 50k

        double totalDeductions = pf + profTax + incomeTax;
        double netSalary = grossSalary - totalDeductions;

        return PaySlip.builder()
                .employee(employee)
                .branch(employee.getBranch())
                .payMonth(payMonth)
                .basicPay(basicPay)
                .houseRentAllowance(hra)
                .dearnessAllowance(da)
                .travelAllowance(ta)
                .medicalAllowance(ma)
                .grossSalary(grossSalary)
                .providentFund(pf)
                .professionalTax(profTax)
                .incomeTax(incomeTax)
                .totalDeductions(totalDeductions)
                .netSalary(netSalary)
                .generatedDate(LocalDate.now())
                .isCredited(false)
                .bankAccountNumber(employee.getBankAccountNumber())
                .bankName(employee.getBankName())
                .ifscCode(employee.getIfscCode())
                .build();
    }

    private double defaultZero(Double value) {
        return value != null ? value : 0.0;
    }

    private PaySlipResponse mapToResponse(PaySlip ps) {
        return PaySlipResponse.builder()
                .id(ps.getId())
                .employeeName(ps.getEmployee().getName())
                .employeeCode(ps.getEmployee().getEmployeeCode())
                .branchCity(ps.getBranch().getCity())
                .payMonth(ps.getPayMonth())
                .basicPay(ps.getBasicPay())
                .houseRentAllowance(ps.getHouseRentAllowance())
                .dearnessAllowance(ps.getDearnessAllowance())
                .travelAllowance(ps.getTravelAllowance())
                .medicalAllowance(ps.getMedicalAllowance())
                .grossSalary(ps.getGrossSalary())
                .providentFund(ps.getProvidentFund())
                .professionalTax(ps.getProfessionalTax())
                .incomeTax(ps.getIncomeTax())
                .totalDeductions(ps.getTotalDeductions())
                .netSalary(ps.getNetSalary())
                .generatedDate(ps.getGeneratedDate())
                .isCredited(ps.getIsCredited())
                .creditedDate(ps.getCreditedDate())
                .bankAccountNumber(ps.getBankAccountNumber())
                .bankName(ps.getBankName())
                .build();
    }
}
