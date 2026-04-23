package com.cccms.repository;

import com.cccms.model.Truck;
import com.cccms.model.TruckStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TruckRepository extends JpaRepository<Truck, Long> {

    List<Truck> findByCurrentBranchIdAndStatus(Long branchId, TruckStatus status);

    List<Truck> findByStatus(TruckStatus status);

    List<Truck> findByCurrentBranchId(Long branchId);

    Optional<Truck> findByRegistrationNumber(String registrationNumber);

    Optional<Truck> findFirstByCurrentBranchIdAndStatusOrderByIdAsc(Long branchId, TruckStatus status);
}
