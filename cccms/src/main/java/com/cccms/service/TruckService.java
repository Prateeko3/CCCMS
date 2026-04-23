package com.cccms.service;

import com.cccms.dto.TruckExpenseRequest;
import com.cccms.dto.TruckRequest;
import com.cccms.dto.TruckResponse;
import com.cccms.model.*;
import com.cccms.repository.TripLogRepository;
import com.cccms.repository.TruckExpenseRepository;
import com.cccms.repository.TruckRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TruckService {

    private final TruckRepository truckRepository;
    private final TripLogRepository tripLogRepository;
    private final TruckExpenseRepository truckExpenseRepository;
    private final BranchService branchService;

    @Transactional
    public Truck registerTruck(TruckRequest request) {
        Branch branch = branchService.getBranchById(request.getCurrentBranchId());

        Truck truck = Truck.builder()
                .registrationNumber(request.getRegistrationNumber())
                .capacityCubicMeters(request.getCapacityCubicMeters())
                .currentBranch(branch)
                .status(TruckStatus.AVAILABLE)
                .totalKmCovered(0.0)
                .isActive(true)
                .build();

        return truckRepository.save(truck);
    }

    public Truck getTruckById(Long id) {
        return truckRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Truck not found with id: " + id));
    }

    public List<TruckResponse> getAllTrucks() {
        return truckRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<TruckResponse> getTrucksByBranch(Long branchId) {
        return truckRepository.findByCurrentBranchId(branchId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<TruckResponse> getTrucksByStatus(TruckStatus status) {
        return truckRepository.findByStatus(status).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public TruckResponse getTruckStatus(Long truckId) {
        Truck truck = getTruckById(truckId);
        TruckResponse response = mapToResponse(truck);

        // If in transit, find current trip details
        if (truck.getStatus() == TruckStatus.IN_TRANSIT) {
            List<TripLog> activeTrips = tripLogRepository.findActiveTrips(truckId);
            if (!activeTrips.isEmpty()) {
                TripLog activeTrip = activeTrips.get(0);
                response.setFromBranchCity(activeTrip.getFromBranch().getCity());
                response.setToBranchCity(activeTrip.getToBranch().getCity());
            }
        }

        return response;
    }

    @Transactional
    public TruckExpense addExpense(TruckExpenseRequest request) {
        Truck truck = getTruckById(request.getTruckId());
        Branch branch = branchService.getBranchById(request.getBranchId());

        TruckExpense expense = TruckExpense.builder()
                .truck(truck)
                .branch(branch)
                .fuelCharge(request.getFuelCharge())
                .repairCharge(request.getRepairCharge())
                .description(request.getDescription())
                .date(request.getDate())
                .build();

        return truckExpenseRepository.save(expense);
    }

    @Transactional
    public void updateTruckArrival(Long truckId, Long branchId) {
        Truck truck = getTruckById(truckId);
        Branch branch = branchService.getBranchById(branchId);

        truck.setCurrentBranch(branch);
        truck.setStatus(TruckStatus.WAITING_AT_BRANCH);
        truckRepository.save(truck);

        // Update active trip with arrival time
        List<TripLog> activeTrips = tripLogRepository.findActiveTrips(truckId);
        for (TripLog trip : activeTrips) {
            trip.setArrivalTime(java.time.LocalDateTime.now());
            tripLogRepository.save(trip);
        }
    }

    private TruckResponse mapToResponse(Truck truck) {
        return TruckResponse.builder()
                .id(truck.getId())
                .registrationNumber(truck.getRegistrationNumber())
                .capacityCubicMeters(truck.getCapacityCubicMeters())
                .currentBranchCity(truck.getCurrentBranch() != null
                        ? truck.getCurrentBranch().getCity() : null)
                .status(truck.getStatus())
                .totalKmCovered(truck.getTotalKmCovered())
                .build();
    }
}
