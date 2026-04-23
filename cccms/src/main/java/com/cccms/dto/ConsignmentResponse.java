package com.cccms.dto;

import com.cccms.model.ConsignmentStatus;
import com.cccms.model.ConsignmentType;
import lombok.*;

import java.time.LocalDateTime;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class ConsignmentResponse {

    private Long id;
    private String consignmentNumber;
    private ConsignmentType type;
    private Double volumeCubicMeters;
    private Double weight;

    private String senderName;
    private String senderAddress;
    private String senderPhone;

    private String receiverName;
    private String receiverAddress;
    private String receiverPhone;

    private String sourceBranchCity;
    private String destinationBranchCity;
    private String currentBranchCity;

    private Double charge;
    private Double distanceKm;
    private ConsignmentStatus status;

    private LocalDateTime bookedAt;
    private LocalDateTime dispatchedAt;
    private LocalDateTime deliveredAt;
}
