package com.cccms.dto;

import com.cccms.model.ConsignmentStatus;
import lombok.*;

import java.time.LocalDateTime;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class TrackingResponse {

    private String consignmentNumber;
    private ConsignmentStatus status;
    private String sourceBranchCity;
    private String destinationBranchCity;
    private String currentLocation;
    private LocalDateTime bookedAt;
    private LocalDateTime dispatchedAt;
    private LocalDateTime deliveredAt;
}
