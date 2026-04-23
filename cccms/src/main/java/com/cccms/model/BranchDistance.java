package com.cccms.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "branch_distances",
       uniqueConstraints = @UniqueConstraint(columnNames = {"source_branch_id", "destination_branch_id"}))
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class BranchDistance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "source_branch_id", nullable = false)
    private Branch sourceBranch;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "destination_branch_id", nullable = false)
    private Branch destinationBranch;

    @Column(nullable = false)
    private Double distanceKm;
}
