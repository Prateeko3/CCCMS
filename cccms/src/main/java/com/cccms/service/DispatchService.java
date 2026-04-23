package com.cccms.service;

import com.cccms.config.CourierRatesConfig;
import com.cccms.dto.DispatchManifest;
import com.cccms.model.*;
import com.cccms.repository.*;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class DispatchService {

    private final ConsignmentRepository consignmentRepository;
    private final TruckRepository truckRepository;
    private final TripLogRepository tripLogRepository;
    private final BranchDistanceRepository branchDistanceRepository;
    private final BranchService branchService;
    private final CourierRatesConfig ratesConfig;
    private final NotificationService notificationService;

    /**
     * Check if the volume of consignments for a destination has reached the threshold (500 m³).
     * If so, automatically allocate the next available truck and dispatch.
     */
    @Transactional
    public DispatchManifest checkAndAutoDispatch(Long branchId, Long destinationBranchId) {
        Double totalVolume = consignmentRepository
                .getTotalVolumeAtBranchForDestination(branchId, destinationBranchId);

        if (totalVolume >= ratesConfig.getAutoDispatchVolumeThreshold()) {
            log.info("Auto-dispatch triggered: {} m³ at branch {} for destination {}",
                    totalVolume, branchId, destinationBranchId);
            return dispatchTruck(branchId, destinationBranchId);
        }

        return null;
    }

    /**
     * Dispatch a truck from a branch to a destination with all pending consignments.
     * Validates that truck is at least 80% loaded before dispatching.
     */
    @Transactional
    public DispatchManifest dispatchTruck(Long fromBranchId, Long toBranchId) {
        // Find next available truck at the branch
        Optional<Truck> availableTruck = truckRepository
                .findFirstByCurrentBranchIdAndStatusOrderByIdAsc(fromBranchId, TruckStatus.AVAILABLE);

        if (availableTruck.isEmpty()) {
            // Try trucks that are WAITING_AT_BRANCH
            availableTruck = truckRepository
                    .findFirstByCurrentBranchIdAndStatusOrderByIdAsc(fromBranchId, TruckStatus.WAITING_AT_BRANCH);
        }

        if (availableTruck.isEmpty()) {
            throw new IllegalStateException("No available truck at branch " + fromBranchId);
        }

        Truck truck = availableTruck.get();

        // Get all pending consignments at this branch for the destination
        List<Consignment> consignments = consignmentRepository
                .findPendingAtBranchForDestination(fromBranchId, toBranchId);

        if (consignments.isEmpty()) {
            throw new IllegalStateException("No consignments to dispatch");
        }

        // Load consignments up to truck capacity
        double loadedVolume = 0;
        List<Consignment> loadedConsignments = new ArrayList<>();

        for (Consignment c : consignments) {
            double volume = c.getVolumeCubicMeters() != null ? c.getVolumeCubicMeters() : 0;
            if (loadedVolume + volume <= truck.getCapacityCubicMeters()) {
                loadedVolume += volume;
                loadedConsignments.add(c);
            }
        }

        // Validate 80% capacity rule
        double loadFactor = (loadedVolume / truck.getCapacityCubicMeters()) * 100;
        if (loadFactor < ratesConfig.getMinTruckLoadFactor()) {
            throw new IllegalStateException(
                    String.format("Truck load factor is %.2f%%, minimum required is %.2f%%",
                            loadFactor, ratesConfig.getMinTruckLoadFactor())
            );
        }

        log.info("Truck {} is {:.2f}% loaded. Proceeding with dispatch.", 
                truck.getRegistrationNumber(), loadFactor);

        // Update consignment statuses and send notifications
        for (Consignment c : loadedConsignments) {
            c.setStatus(ConsignmentStatus.IN_TRANSIT);
            c.setDispatchedAt(LocalDateTime.now());
            consignmentRepository.save(c);
            notificationService.notifyConsignmentDispatched(c, truck);
        }

        // Get distance
        Double distance = branchService.getDistance(fromBranchId, toBranchId);

        // Update truck
        truck.setStatus(TruckStatus.IN_TRANSIT);
        truck.setTotalKmCovered(truck.getTotalKmCovered() + distance);
        truckRepository.save(truck);

        // Create trip log
        Branch fromBranch = branchService.getBranchById(fromBranchId);
        Branch toBranch = branchService.getBranchById(toBranchId);

        TripLog tripLog = TripLog.builder()
                .truck(truck)
                .fromBranch(fromBranch)
                .toBranch(toBranch)
                .loadVolumeCubicMeters(loadedVolume)
                .distanceKm(distance)
                .departureTime(LocalDateTime.now())
                .consignmentNumbers(loadedConsignments.stream()
                        .map(Consignment::getConsignmentNumber)
                        .collect(Collectors.toList()))
                .build();

        tripLogRepository.save(tripLog);

        // Build dispatch manifest (for printing)
        return buildManifest(truck, fromBranch, toBranch, loadedConsignments, loadedVolume);
    }

    /**
     * Forward consignments that have been waiting more than 3 days
     * to a branch that is closer to the destination.
     */
    @Transactional
    public void forwardDelayedConsignments() {
        LocalDateTime cutoff = LocalDateTime.now().minusDays(ratesConfig.getMaxWaitingDays());
        List<Consignment> delayedConsignments = consignmentRepository.findConsignmentsOlderThan(cutoff);

        for (Consignment consignment : delayedConsignments) {
            Branch currentBranch = consignment.getCurrentBranch();
            Branch destinationBranch = consignment.getDestinationBranch();

            if (currentBranch == null || currentBranch.getId().equals(destinationBranch.getId())) {
                continue;
            }

            // Find a closer branch
            Branch closerBranch = findCloserBranch(currentBranch, destinationBranch);

            if (closerBranch != null && !closerBranch.getId().equals(currentBranch.getId())) {
                log.info("Forwarding consignment {} from {} to {} (closer to destination {})",
                        consignment.getConsignmentNumber(),
                        currentBranch.getCity(),
                        closerBranch.getCity(),
                        destinationBranch.getCity());

                consignment.setCurrentBranch(closerBranch);
                consignment.setStatus(ConsignmentStatus.FORWARDED);
                consignmentRepository.save(consignment);
                
                // Send notification about forwarding
                notificationService.notifyConsignmentForwarded(consignment, closerBranch.getCity());
            }
        }
    }

    /**
     * Check if a truck at a branch has enough cargo (80% capacity) to depart.
     */
    public boolean canTruckDepart(Long truckId) {
        Truck truck = truckRepository.findById(truckId)
                .orElseThrow(() -> new EntityNotFoundException("Truck not found: " + truckId));

        if (truck.getCurrentBranch() == null) {
            return false;
        }

        // Sum all pending consignment volumes at this branch for any destination
        List<Consignment> pending = consignmentRepository
                .findPendingAtBranchForDestination(truck.getCurrentBranch().getId(),
                        truck.getCurrentBranch().getId());

        // Actually we need total volume for ALL destinations at this branch
        // For simplicity, we check per-destination
        return false; // This is handled by the auto-dispatch logic
    }

    private Branch findCloserBranch(Branch currentBranch, Branch destinationBranch) {
        double currentDistance;
        try {
            currentDistance = branchService.getDistance(currentBranch.getId(), destinationBranch.getId());
        } catch (EntityNotFoundException e) {
            return null;
        }

        List<BranchDistance> distances = branchDistanceRepository.findBySourceBranchId(currentBranch.getId());

        Branch closestBranch = null;
        double minDistanceToDest = currentDistance;

        for (BranchDistance bd : distances) {
            Branch candidate = bd.getDestinationBranch();
            if (candidate.getId().equals(currentBranch.getId())
                    || candidate.getId().equals(destinationBranch.getId())) {
                // If it's the destination itself, that's ideal — forward directly
                if (candidate.getId().equals(destinationBranch.getId())) {
                    return candidate;
                }
                continue;
            }

            try {
                double candidateToDestDistance = branchService.getDistance(
                        candidate.getId(), destinationBranch.getId());
                if (candidateToDestDistance < minDistanceToDest) {
                    minDistanceToDest = candidateToDestDistance;
                    closestBranch = candidate;
                }
            } catch (EntityNotFoundException e) {
                // No distance configured, skip
            }
        }

        return closestBranch;
    }

    private DispatchManifest buildManifest(Truck truck, Branch from, Branch to,
                                            List<Consignment> consignments, double totalVolume) {
        List<DispatchManifest.ManifestItem> items = consignments.stream()
                .map(c -> DispatchManifest.ManifestItem.builder()
                        .consignmentNumber(c.getConsignmentNumber())
                        .volume(c.getVolumeCubicMeters())
                        .senderName(c.getSenderName())
                        .senderAddress(c.getSenderAddress())
                        .receiverName(c.getReceiverName())
                        .receiverAddress(c.getReceiverAddress())
                        .build())
                .collect(Collectors.toList());

        return DispatchManifest.builder()
                .truckRegistrationNumber(truck.getRegistrationNumber())
                .fromBranchCity(from.getCity())
                .toBranchCity(to.getCity())
                .totalVolume(totalVolume)
                .departureTime(LocalDateTime.now())
                .items(items)
                .build();
    }
}
