package com.cccms.dto;

import com.cccms.model.TruckStatus;
import lombok.*;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class TruckResponse {

    private Long id;
    private String registrationNumber;
    private Double capacityCubicMeters;
    private String currentBranchCity;
    private TruckStatus status;
    private Double totalKmCovered;

    // If in transit, show route info
    private String fromBranchCity;
    private String toBranchCity;
}
