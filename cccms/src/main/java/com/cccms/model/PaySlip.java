package com.cccms.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "pay_slips",
       uniqueConstraints = @UniqueConstraint(columnNames = {"employee_id", "pay_month"}))
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class PaySlip {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "branch_id", nullable = false)
    private Branch branch;

    // Stored as "2026-04" format
    @Column(nullable = false)
    private String payMonth;

    @Column(nullable = false)
    private Double basicPay;

    private Double houseRentAllowance;
    private Double dearnessAllowance;
    private Double travelAllowance;
    private Double medicalAllowance;

    @Column(nullable = false)
    private Double grossSalary;

    // Deductions
    private Double providentFund;
    private Double professionalTax;
    private Double incomeTax;

    @Column(nullable = false)
    private Double totalDeductions;

    @Column(nullable = false)
    private Double netSalary;

    @Column(nullable = false)
    private LocalDate generatedDate;

    @Column(nullable = false)
    @Builder.Default
    private Boolean isCredited = false;

    private LocalDate creditedDate;

    // Bank details snapshot
    private String bankAccountNumber;
    private String bankName;
    private String ifscCode;
}
