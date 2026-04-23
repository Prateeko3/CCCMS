package com.cccms.repository;

import com.cccms.model.BranchDistance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BranchDistanceRepository extends JpaRepository<BranchDistance, Long> {

    Optional<BranchDistance> findBySourceBranchIdAndDestinationBranchId(Long sourceId, Long destId);

    List<BranchDistance> findBySourceBranchId(Long sourceId);

    List<BranchDistance> findByDestinationBranchId(Long destId);
}
