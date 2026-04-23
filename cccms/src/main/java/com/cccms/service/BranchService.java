package com.cccms.service;

import com.cccms.dto.BranchDistanceRequest;
import com.cccms.dto.BranchRequest;
import com.cccms.model.Branch;
import com.cccms.model.BranchDistance;
import com.cccms.repository.BranchDistanceRepository;
import com.cccms.repository.BranchRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BranchService {

    private final BranchRepository branchRepository;
    private final BranchDistanceRepository branchDistanceRepository;

    @Transactional
    public Branch createBranch(BranchRequest request) {
        if (branchRepository.existsByCity(request.getCity())) {
            throw new IllegalArgumentException("Branch already exists in city: " + request.getCity());
        }

        Branch branch = Branch.builder()
                .city(request.getCity())
                .address(request.getAddress())
                .contactNumber(request.getContactNumber())
                .rentalCharge(request.getRentalCharge())
                .isActive(true)
                .build();

        return branchRepository.save(branch);
    }

    public Branch getBranchById(Long id) {
        return branchRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Branch not found with id: " + id));
    }

    public Branch getBranchByCity(String city) {
        return branchRepository.findByCity(city)
                .orElseThrow(() -> new EntityNotFoundException("Branch not found in city: " + city));
    }

    public List<Branch> getAllBranches() {
        return branchRepository.findAll();
    }

    @Transactional
    public Branch updateBranch(Long id, BranchRequest request) {
        Branch branch = getBranchById(id);
        branch.setCity(request.getCity());
        branch.setAddress(request.getAddress());
        branch.setContactNumber(request.getContactNumber());
        branch.setRentalCharge(request.getRentalCharge());
        return branchRepository.save(branch);
    }

    @Transactional
    public BranchDistance setDistance(BranchDistanceRequest request) {
        Branch source = getBranchById(request.getSourceBranchId());
        Branch destination = getBranchById(request.getDestinationBranchId());

        // Update existing or create new
        BranchDistance distance = branchDistanceRepository
                .findBySourceBranchIdAndDestinationBranchId(source.getId(), destination.getId())
                .orElse(BranchDistance.builder()
                        .sourceBranch(source)
                        .destinationBranch(destination)
                        .build());

        distance.setDistanceKm(request.getDistanceKm());
        BranchDistance saved = branchDistanceRepository.save(distance);

        // Also save reverse direction
        BranchDistance reverse = branchDistanceRepository
                .findBySourceBranchIdAndDestinationBranchId(destination.getId(), source.getId())
                .orElse(BranchDistance.builder()
                        .sourceBranch(destination)
                        .destinationBranch(source)
                        .build());
        reverse.setDistanceKm(request.getDistanceKm());
        branchDistanceRepository.save(reverse);

        return saved;
    }

    public Double getDistance(Long sourceBranchId, Long destBranchId) {
        return branchDistanceRepository
                .findBySourceBranchIdAndDestinationBranchId(sourceBranchId, destBranchId)
                .map(BranchDistance::getDistanceKm)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Distance not configured between branches: " + sourceBranchId + " and " + destBranchId));
    }

    public List<BranchDistance> getDistancesFromBranch(Long branchId) {
        return branchDistanceRepository.findBySourceBranchId(branchId);
    }
}
