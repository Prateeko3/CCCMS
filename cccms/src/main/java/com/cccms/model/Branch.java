package com.cccms.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "branches")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class Branch {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String city;

    @Column(nullable = false)
    private String address;

    @Column(nullable = false)
    private String contactNumber;

    private Double rentalCharge;

    @Column(nullable = false)
    private Boolean isActive = true;
}
