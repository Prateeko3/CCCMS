package com.cccms.dto;

import com.cccms.model.ConsignmentType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class ChargeEstimateRequest {

    @NotNull(message = "Consignment type is required")
    private ConsignmentType type;

    @Positive(message = "Volume must be positive")
    private Double volumeCubicMeters;

    @NotNull(message = "Weight is required")
    @Positive(message = "Weight must be positive")
    private Double weight;

    @NotNull(message = "Source branch ID is required")
    private Long sourceBranchId;

    @NotNull(message = "Destination branch ID is required")
    private Long destinationBranchId;
}
