package com.cccms.repository;

import com.cccms.model.Consignment;
import com.cccms.model.ConsignmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ConsignmentRepository extends JpaRepository<Consignment, Long> {

    Optional<Consignment> findByConsignmentNumber(String consignmentNumber);

    List<Consignment> findByStatus(ConsignmentStatus status);

    List<Consignment> findBySourceBranchIdAndDestinationBranchId(Long sourceId, Long destId);

    // Find consignments waiting at a branch for a specific destination
    @Query("SELECT c FROM Consignment c WHERE c.currentBranch.id = :branchId " +
           "AND c.destinationBranch.id = :destBranchId " +
           "AND c.status IN ('BOOKED', 'WAITING_FOR_DISPATCH', 'FORWARDED')")
    List<Consignment> findPendingAtBranchForDestination(
            @Param("branchId") Long branchId,
            @Param("destBranchId") Long destBranchId);

    // Total volume of consignments waiting at a branch for a specific destination
    @Query("SELECT COALESCE(SUM(c.volumeCubicMeters), 0) FROM Consignment c " +
           "WHERE c.currentBranch.id = :branchId " +
           "AND c.destinationBranch.id = :destBranchId " +
           "AND c.status IN ('BOOKED', 'WAITING_FOR_DISPATCH', 'FORWARDED')")
    Double getTotalVolumeAtBranchForDestination(
            @Param("branchId") Long branchId,
            @Param("destBranchId") Long destBranchId);

    // Find consignments that have been waiting more than 3 days and not yet dispatched
    @Query("SELECT c FROM Consignment c WHERE c.bookedAt <= :cutoffTime " +
           "AND c.status IN ('BOOKED', 'WAITING_FOR_DISPATCH')")
    List<Consignment> findConsignmentsOlderThan(@Param("cutoffTime") LocalDateTime cutoffTime);

    // Consignments by sender phone
    List<Consignment> findBySenderPhone(String senderPhone);
}
