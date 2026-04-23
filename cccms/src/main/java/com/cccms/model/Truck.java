package com.cccms.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "trucks")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class Truck {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String registrationNumber;

    @Column(nullable = false)
    private Double capacityCubicMeters;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "current_branch_id")
    private Branch currentBranch;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TruckStatus status;

    // Total kilometers covered by this truck
    private Double totalKmCovered = 0.0;

    private Boolean isActive = true;
}
