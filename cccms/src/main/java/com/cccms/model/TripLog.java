package com.cccms.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "trip_logs")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class TripLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "truck_id", nullable = false)
    private Truck truck;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "from_branch_id", nullable = false)
    private Branch fromBranch;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "to_branch_id", nullable = false)
    private Branch toBranch;

    private Double loadVolumeCubicMeters;

    private Double distanceKm;

    @Column(nullable = false)
    private LocalDateTime departureTime;

    private LocalDateTime arrivalTime;

    // Consignment numbers loaded in this trip
    @ElementCollection
    @CollectionTable(name = "trip_consignments", joinColumns = @JoinColumn(name = "trip_log_id"))
    @Column(name = "consignment_number")
    @Builder.Default
    private List<String> consignmentNumbers = new ArrayList<>();
}
