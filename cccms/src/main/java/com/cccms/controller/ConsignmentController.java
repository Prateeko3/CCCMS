package com.cccms.controller;

import com.cccms.dto.*;
import com.cccms.model.ConsignmentStatus;
import com.cccms.service.ConsignmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/consignments")
@RequiredArgsConstructor
@Tag(name = "Consignments", description = "Manage courier consignments and tracking")
public class ConsignmentController {

    private final ConsignmentService consignmentService;

    @PostMapping("/book")
    @PreAuthorize("hasAnyRole('USER', 'CLERK', 'MANAGER', 'ADMIN')")
    @Operation(
            summary = "Book a new consignment",
            description = "Book a new parcel or small article consignment with sender and receiver details"
    )
    @ApiResponse(responseCode = "201", description = "Consignment booked successfully")
    @ApiResponse(responseCode = "400", description = "Invalid request data")
    public ResponseEntity<ConsignmentResponse> bookConsignment(
            @Valid @RequestBody ConsignmentBookingRequest request) {
        ConsignmentResponse response = consignmentService.bookConsignment(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/track/{consignmentNumber}")
    @PreAuthorize("permitAll()")
    @Operation(
            summary = "Track a consignment",
            description = "Get real-time tracking information for a consignment using its tracking ID"
    )
    @ApiResponse(responseCode = "200", description = "Tracking information retrieved")
    @ApiResponse(responseCode = "404", description = "Consignment not found")
    public ResponseEntity<TrackingResponse> trackConsignment(
            @Parameter(description = "Unique consignment tracking ID")
            @PathVariable String consignmentNumber) {
        return ResponseEntity.ok(consignmentService.trackConsignment(consignmentNumber));
    }

    @GetMapping("/{consignmentNumber}")
    @PreAuthorize("hasAnyRole('USER', 'CLERK', 'MANAGER', 'ADMIN')")
    @Operation(summary = "Get consignment details")
    @ApiResponse(responseCode = "200", description = "Consignment details retrieved")
    public ResponseEntity<ConsignmentResponse> getConsignment(
            @Parameter(description = "Consignment tracking ID")
            @PathVariable String consignmentNumber) {
        return ResponseEntity.ok(consignmentService.getConsignment(consignmentNumber));
    }

    @GetMapping("/status/{status}")
    @PreAuthorize("hasAnyRole('CLERK', 'MANAGER', 'ADMIN')")
    @Operation(summary = "Get consignments by status")
    @ApiResponse(responseCode = "200", description = "Consignments retrieved")
    public ResponseEntity<List<ConsignmentResponse>> getByStatus(
            @Parameter(description = "Consignment status filter")
            @PathVariable ConsignmentStatus status) {
        return ResponseEntity.ok(consignmentService.getConsignmentsByStatus(status));
    }

    @GetMapping("/sender/{phone}")
    @PreAuthorize("hasAnyRole('CLERK', 'MANAGER', 'ADMIN')")
    @Operation(summary = "Get consignments by sender phone")
    @ApiResponse(responseCode = "200", description = "Consignments retrieved")
    public ResponseEntity<List<ConsignmentResponse>> getBySender(
            @Parameter(description = "Sender phone number")
            @PathVariable String phone) {
        return ResponseEntity.ok(consignmentService.getConsignmentsBySender(phone));
    }

    @PostMapping("/estimate")
    @PreAuthorize("permitAll()")
    @Operation(
            summary = "Estimate consignment charge",
            description = "Calculate estimated charge for a consignment before booking"
    )
    @ApiResponse(responseCode = "200", description = "Charge estimated successfully")
    public ResponseEntity<Double> estimateCharge(
            @Valid @RequestBody ChargeEstimateRequest request) {
        double charge = consignmentService.estimateCharge(
                request.getType(),
                request.getVolumeCubicMeters(),
                request.getWeight(),
                request.getSourceBranchId(),
                request.getDestinationBranchId()
        );
        return ResponseEntity.ok(charge);
    }

    @PatchMapping("/{consignmentNumber}/status")
    @PreAuthorize("hasAnyRole('CLERK', 'MANAGER', 'ADMIN')")
    @Operation(summary = "Update consignment status")
    @ApiResponse(responseCode = "200", description = "Status updated successfully")
    public ResponseEntity<Void> updateStatus(
            @Parameter(description = "Consignment tracking ID")
            @PathVariable String consignmentNumber,
            @Parameter(description = "New status")
            @RequestParam ConsignmentStatus status) {
        consignmentService.updateStatus(consignmentNumber, status);
        return ResponseEntity.ok().build();
    }
}
