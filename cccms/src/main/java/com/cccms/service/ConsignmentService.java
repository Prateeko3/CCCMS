package com.cccms.service;

import com.cccms.config.CourierRatesConfig;
import com.cccms.dto.ConsignmentBookingRequest;
import com.cccms.dto.ConsignmentResponse;
import com.cccms.dto.TrackingResponse;
import com.cccms.model.*;
import com.cccms.repository.ConsignmentRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ConsignmentService {

    private final ConsignmentRepository consignmentRepository;
    private final BranchService branchService;
    private final ChargeCalculationService chargeCalculationService;
    private final CourierRatesConfig ratesConfig;

    @Transactional
    public ConsignmentResponse bookConsignment(ConsignmentBookingRequest request) {
        // Basic request validation to return clear errors instead of NPEs
        if (request.getWeight() == null) {
            throw new IllegalArgumentException("Weight is required");
        }
        if (request.getWeight() <= 0) {
            throw new IllegalArgumentException("Weight must be positive");
        }

        if (request.getType() == null) {
            throw new IllegalArgumentException("Consignment type is required");
        }

        if (request.getType() == com.cccms.model.ConsignmentType.PARCEL) {
            if (request.getVolumeCubicMeters() == null) {
                throw new IllegalArgumentException("Volume (m3) is required for PARCEL");
            }
            if (request.getVolumeCubicMeters() <= 0) {
                throw new IllegalArgumentException("Volume must be positive for PARCEL");
            }
        }

        Branch source = branchService.getBranchById(request.getSourceBranchId());
        Branch destination = branchService.getBranchById(request.getDestinationBranchId());

        if (source.getId().equals(destination.getId())) {
            throw new IllegalArgumentException("Source and destination branches cannot be the same");
        }

        double distanceKm = branchService.getDistance(source.getId(), destination.getId());

        double charge = chargeCalculationService.calculateCharge(
                request.getType(),
                request.getVolumeCubicMeters(),
                request.getWeight(),
                distanceKm
        );

        String consignmentNumber = generateConsignmentNumber();

        Consignment consignment = Consignment.builder()
                .consignmentNumber(consignmentNumber)
                .type(request.getType())
                .volumeCubicMeters(request.getVolumeCubicMeters())
                .weight(request.getWeight())
                .senderName(request.getSenderName())
                .senderAddress(request.getSenderAddress())
                .senderPhone(request.getSenderPhone())
                .receiverName(request.getReceiverName())
                .receiverAddress(request.getReceiverAddress())
                .receiverPhone(request.getReceiverPhone())
                .sourceBranch(source)
                .destinationBranch(destination)
                .currentBranch(source)
                .charge(charge)
                .distanceKm(distanceKm)
                .status(ConsignmentStatus.BOOKED)
                .bookedAt(LocalDateTime.now())
                .build();

        Consignment saved = consignmentRepository.save(consignment);
        return mapToResponse(saved);
    }

    public TrackingResponse trackConsignment(String consignmentNumber) {
        Consignment consignment = consignmentRepository.findByConsignmentNumber(consignmentNumber)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Consignment not found: " + consignmentNumber));

        String currentLocation = consignment.getCurrentBranch() != null
                ? consignment.getCurrentBranch().getCity()
                : "In Transit";

        return TrackingResponse.builder()
                .consignmentNumber(consignment.getConsignmentNumber())
                .status(consignment.getStatus())
                .sourceBranchCity(consignment.getSourceBranch().getCity())
                .destinationBranchCity(consignment.getDestinationBranch().getCity())
                .currentLocation(currentLocation)
                .bookedAt(consignment.getBookedAt())
                .dispatchedAt(consignment.getDispatchedAt())
                .deliveredAt(consignment.getDeliveredAt())
                .build();
    }

    public ConsignmentResponse getConsignment(String consignmentNumber) {
        Consignment consignment = consignmentRepository.findByConsignmentNumber(consignmentNumber)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Consignment not found: " + consignmentNumber));
        return mapToResponse(consignment);
    }

    public List<ConsignmentResponse> getConsignmentsByStatus(ConsignmentStatus status) {
        return consignmentRepository.findByStatus(status).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<ConsignmentResponse> getConsignmentsBySender(String senderPhone) {
        return consignmentRepository.findBySenderPhone(senderPhone).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public double estimateCharge(ConsignmentType type, Double volume, Double weight,
                                  Long sourceBranchId, Long destBranchId) {
        double distance = branchService.getDistance(sourceBranchId, destBranchId);
        return chargeCalculationService.calculateCharge(type, volume, weight, distance);
    }

    @Transactional
    public void updateStatus(String consignmentNumber, ConsignmentStatus newStatus) {
        Consignment consignment = consignmentRepository.findByConsignmentNumber(consignmentNumber)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Consignment not found: " + consignmentNumber));
        consignment.setStatus(newStatus);

        if (newStatus == ConsignmentStatus.IN_TRANSIT) {
            consignment.setDispatchedAt(LocalDateTime.now());
        } else if (newStatus == ConsignmentStatus.DELIVERED) {
            consignment.setDeliveredAt(LocalDateTime.now());
        }

        consignmentRepository.save(consignment);
    }

    private String generateConsignmentNumber() {
        return "CCN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    private ConsignmentResponse mapToResponse(Consignment c) {
        return ConsignmentResponse.builder()
                .id(c.getId())
                .consignmentNumber(c.getConsignmentNumber())
                .type(c.getType())
                .volumeCubicMeters(c.getVolumeCubicMeters())
                .weight(c.getWeight())
                .senderName(c.getSenderName())
                .senderAddress(c.getSenderAddress())
                .senderPhone(c.getSenderPhone())
                .receiverName(c.getReceiverName())
                .receiverAddress(c.getReceiverAddress())
                .receiverPhone(c.getReceiverPhone())
                .sourceBranchCity(c.getSourceBranch().getCity())
                .destinationBranchCity(c.getDestinationBranch().getCity())
                .currentBranchCity(c.getCurrentBranch() != null ? c.getCurrentBranch().getCity() : null)
                .charge(c.getCharge())
                .distanceKm(c.getDistanceKm())
                .status(c.getStatus())
                .bookedAt(c.getBookedAt())
                .dispatchedAt(c.getDispatchedAt())
                .deliveredAt(c.getDeliveredAt())
                .build();
    }
}
