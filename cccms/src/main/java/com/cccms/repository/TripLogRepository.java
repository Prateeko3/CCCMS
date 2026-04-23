package com.cccms.repository;

import com.cccms.model.TripLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TripLogRepository extends JpaRepository<TripLog, Long> {

    List<TripLog> findByTruckId(Long truckId);

    List<TripLog> findByTruckIdAndDepartureTimeBetween(Long truckId,
                                                        LocalDateTime start, LocalDateTime end);

    // Trips between two branches in a time period
    List<TripLog> findByFromBranchIdAndToBranchIdAndDepartureTimeBetween(
            Long fromBranchId, Long toBranchId, LocalDateTime start, LocalDateTime end);

    // Find current trip (departed but not arrived)
    @Query("SELECT t FROM TripLog t WHERE t.truck.id = :truckId AND t.arrivalTime IS NULL")
    List<TripLog> findActiveTrips(@Param("truckId") Long truckId);

    // All trips in a time period
    List<TripLog> findByDepartureTimeBetween(LocalDateTime start, LocalDateTime end);
}
