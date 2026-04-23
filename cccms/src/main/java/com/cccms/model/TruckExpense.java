package com.cccms.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "truck_expenses")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class TruckExpense {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "truck_id", nullable = false)
    private Truck truck;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "branch_id", nullable = false)
    private Branch branch;

    private Double fuelCharge;

    private Double repairCharge;

    private String description;

    @Column(nullable = false)
    private LocalDate date;
}
