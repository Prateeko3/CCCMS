package com.cccms.controller;

import com.cccms.dto.DispatchManifest;
import com.cccms.service.DispatchService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dispatch")
@RequiredArgsConstructor
@Tag(name = "Dispatch Management", description = "Manage truck dispatch and consignment routing")
public class DispatchController {

    private final DispatchService dispatchService;

    /**
     * Manually dispatch a truck from one branch to another.
     * Validates 80% capacity loading before dispatch.
     */
    @PostMapping("/send")
    @PreAuthorize("hasAnyRole('CLERK', 'MANAGER', 'ADMIN')")
    @Operation(
            summary = "Dispatch truck from branch",
            description = "Manually dispatch a truck from one branch to another. Truck must be at least 80% loaded."
    )
    @ApiResponse(responseCode = "200", description = "Truck dispatched successfully")
    @ApiResponse(responseCode = "400", description = "Truck load factor below 80% minimum")
    public ResponseEntity<DispatchManifest> dispatchTruck(
            @Parameter(description = "Source branch ID") @RequestParam Long fromBranchId,
            @Parameter(description = "Destination branch ID") @RequestParam Long toBranchId) {
        DispatchManifest manifest = dispatchService.dispatchTruck(fromBranchId, toBranchId);
        return ResponseEntity.ok(manifest);
    }

    /**
     * Check if auto-dispatch should be triggered for a branch-destination pair.
     */
    @PostMapping("/check-auto")
    @PreAuthorize("hasAnyRole('CLERK', 'MANAGER', 'ADMIN')")
    @Operation(
            summary = "Check auto-dispatch trigger",
            description = "Check if accumulated consignments at a branch have reached the 500m³ threshold for auto-dispatch"
    )
    @ApiResponse(responseCode = "200", description = "Auto-dispatch triggered")
    @ApiResponse(responseCode = "204", description = "Threshold not reached")
    public ResponseEntity<DispatchManifest> checkAutoDispatch(
            @Parameter(description = "Source branch ID") @RequestParam Long branchId,
            @Parameter(description = "Destination branch ID") @RequestParam Long destinationBranchId) {
        DispatchManifest manifest = dispatchService.checkAndAutoDispatch(branchId, destinationBranchId);
        if (manifest != null) {
            return ResponseEntity.ok(manifest);
        }
        return ResponseEntity.noContent().build();
    }

    /**
     * Manually trigger forwarding of delayed consignments.
     */
    @PostMapping("/forward-delayed")
    @PreAuthorize("hasAnyRole('CLERK', 'MANAGER', 'ADMIN')")
    @Operation(
            summary = "Forward delayed consignments",
            description = "Manually trigger forwarding of consignments waiting more than 3 days to closer branches"
    )
    @ApiResponse(responseCode = "200", description = "Forwarding completed")
    public ResponseEntity<String> forwardDelayed() {
        dispatchService.forwardDelayedConsignments();
        return ResponseEntity.ok("Delayed consignment forwarding completed");
    }
}
