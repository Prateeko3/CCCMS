package com.cccms.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "consignments")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class Consignment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String consignmentNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ConsignmentType type;

    // Volume in cubic meters (for parcels)
    private Double volumeCubicMeters;

    // Weight in kg (for parcels: kg per cubic meter, for small articles: in grams)
    private Double weight;

    // Sender details
    @Column(nullable = false)
    private String senderName;

    @Column(nullable = false)
    private String senderAddress;

    @Column(nullable = false)
    private String senderPhone;

    // Receiver details
    @Column(nullable = false)
    private String receiverName;

    @Column(nullable = false)
    private String receiverAddress;

    @Column(nullable = false)
    private String receiverPhone;

    // Branch references
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "source_branch_id", nullable = false)
    private Branch sourceBranch;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "destination_branch_id", nullable = false)
    private Branch destinationBranch;

    // If forwarded to an intermediate branch
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "current_branch_id")
    private Branch currentBranch;

    @Column(nullable = false)
    private Double charge;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ConsignmentStatus status;

    @Column(nullable = false)
    private LocalDateTime bookedAt;

    private LocalDateTime dispatchedAt;

    private LocalDateTime deliveredAt;

    // Distance between source and destination
    private Double distanceKm;
}
