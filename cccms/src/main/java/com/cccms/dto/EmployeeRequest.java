package com.cccms.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class EmployeeRequest {

    @NotBlank(message = "Name is required")
    private String name;

    @NotBlank(message = "Address is required")
    private String address;

    @NotBlank(message = "Phone number is required")
    private String phoneNumber;

    @NotNull(message = "Branch ID is required")
    private Long branchId;

    @NotBlank(message = "Position is required")
    private String position;

    @NotNull(message = "Basic pay is required")
    @Positive(message = "Basic pay must be positive")
    private Double basicPay;

    private Double houseRentAllowance;
    private Double dearnessAllowance;
    private Double travelAllowance;
    private Double medicalAllowance;

    @NotBlank(message = "Bank account number is required")
    private String bankAccountNumber;

    @NotBlank(message = "Bank name is required")
    private String bankName;

    @NotBlank(message = "IFSC code is required")
    private String ifscCode;
}
