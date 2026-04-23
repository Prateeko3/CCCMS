package com.cccms.dto;

import com.cccms.model.ConsignmentType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class ConsignmentBookingRequest {

    @NotNull(message = "Consignment type is required (PARCEL or SMALL_ARTICLE)")
    private ConsignmentType type;

    // For PARCEL: volume in cubic meters
    @Positive(message = "Volume must be positive")
    private Double volumeCubicMeters;

    // For PARCEL: weight in kg per cubic meter; for SMALL_ARTICLE: weight in grams
    @NotNull(message = "Weight is required")
    @Positive(message = "Weight must be positive")
    private Double weight;

    @NotBlank(message = "Sender name is required")
    private String senderName;

    @NotBlank(message = "Sender address is required")
    private String senderAddress;

    @NotBlank(message = "Sender phone is required")
    private String senderPhone;

    @NotBlank(message = "Receiver name is required")
    private String receiverName;

    @NotBlank(message = "Receiver address is required")
    private String receiverAddress;

    @NotBlank(message = "Receiver phone is required")
    private String receiverPhone;

    @NotNull(message = "Source branch ID is required")
    private Long sourceBranchId;

    @NotNull(message = "Destination branch ID is required")
    private Long destinationBranchId;
}
