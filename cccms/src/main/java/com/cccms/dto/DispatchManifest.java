package com.cccms.dto;

import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class DispatchManifest {

    private String truckRegistrationNumber;
    private String fromBranchCity;
    private String toBranchCity;
    private Double totalVolume;
    private LocalDateTime departureTime;
    private List<ManifestItem> items;

    @Getter @Setter
    @NoArgsConstructor @AllArgsConstructor
    @Builder
    public static class ManifestItem {
        private String consignmentNumber;
        private Double volume;
        private String senderName;
        private String senderAddress;
        private String receiverName;
        private String receiverAddress;
    }
}
