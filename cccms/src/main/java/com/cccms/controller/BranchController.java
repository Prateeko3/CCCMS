package com.cccms.controller;

import com.cccms.dto.BranchDistanceRequest;
import com.cccms.dto.BranchRequest;
import com.cccms.model.Branch;
import com.cccms.model.BranchDistance;
import com.cccms.service.BranchService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/branches")
@RequiredArgsConstructor
public class BranchController {

    private final BranchService branchService;

    @PostMapping
    public ResponseEntity<Branch> createBranch(@Valid @RequestBody BranchRequest request) {
        Branch branch = branchService.createBranch(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(branch);
    }

    @GetMapping
    public ResponseEntity<List<Branch>> getAllBranches() {
        return ResponseEntity.ok(branchService.getAllBranches());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Branch> getBranch(@PathVariable Long id) {
        return ResponseEntity.ok(branchService.getBranchById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Branch> updateBranch(@PathVariable Long id,
                                                @Valid @RequestBody BranchRequest request) {
        return ResponseEntity.ok(branchService.updateBranch(id, request));
    }

    @PostMapping("/distance")
    public ResponseEntity<BranchDistance> setDistance(@Valid @RequestBody BranchDistanceRequest request) {
        BranchDistance distance = branchService.setDistance(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(distance);
    }

    @GetMapping("/{id}/distances")
    public ResponseEntity<List<BranchDistance>> getDistances(@PathVariable Long id) {
        return ResponseEntity.ok(branchService.getDistancesFromBranch(id));
    }

    @GetMapping("/{sourceId}/distance/{destId}")
    public ResponseEntity<Double> getDistance(@PathVariable Long sourceId, @PathVariable Long destId) {
        return ResponseEntity.ok(branchService.getDistance(sourceId, destId));
    }
}
