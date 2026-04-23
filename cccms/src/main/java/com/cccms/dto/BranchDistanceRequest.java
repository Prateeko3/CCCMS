package com.cccms.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class BranchDistanceRequest {

    @NotNull(message = "Source branch ID is required")
    private Long sourceBranchId;

    @NotNull(message = "Destination branch ID is required")
    private Long destinationBranchId;

    @NotNull(message = "Distance is required")
    @Positive(message = "Distance must be positive")
    private Double distanceKm;
}
