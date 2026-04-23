package com.cccms.dto;

import lombok.*;

import java.time.LocalDate;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class PaySlipResponse {

    private Long id;
    private String employeeName;
    private String employeeCode;
    private String branchCity;
    private String payMonth;

    private Double basicPay;
    private Double houseRentAllowance;
    private Double dearnessAllowance;
    private Double travelAllowance;
    private Double medicalAllowance;
    private Double grossSalary;

    private Double providentFund;
    private Double professionalTax;
    private Double incomeTax;
    private Double totalDeductions;

    private Double netSalary;
    private LocalDate generatedDate;
    private Boolean isCredited;
    private LocalDate creditedDate;

    private String bankAccountNumber;
    private String bankName;
}
