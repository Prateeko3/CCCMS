package com.cccms.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDate;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class TruckExpenseRequest {

    @NotNull(message = "Truck ID is required")
    private Long truckId;

    @NotNull(message = "Branch ID is required")
    private Long branchId;

    private Double fuelCharge;
    private Double repairCharge;
    private String description;

    @NotNull(message = "Date is required")
    private LocalDate date;
}
