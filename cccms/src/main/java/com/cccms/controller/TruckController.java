package com.cccms.controller;

import com.cccms.dto.TruckExpenseRequest;
import com.cccms.dto.TruckRequest;
import com.cccms.dto.TruckResponse;
import com.cccms.model.Truck;
import com.cccms.model.TruckExpense;
import com.cccms.model.TruckStatus;
import com.cccms.service.TruckService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/trucks")
@RequiredArgsConstructor
public class TruckController {

    private final TruckService truckService;

    @PostMapping
    public ResponseEntity<Truck> registerTruck(@Valid @RequestBody TruckRequest request) {
        Truck truck = truckService.registerTruck(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(truck);
    }

    @GetMapping
    public ResponseEntity<List<TruckResponse>> getAllTrucks() {
        return ResponseEntity.ok(truckService.getAllTrucks());
    }

    @GetMapping("/{id}/status")
    public ResponseEntity<TruckResponse> getTruckStatus(@PathVariable Long id) {
        return ResponseEntity.ok(truckService.getTruckStatus(id));
    }

    @GetMapping("/branch/{branchId}")
    public ResponseEntity<List<TruckResponse>> getTrucksByBranch(@PathVariable Long branchId) {
        return ResponseEntity.ok(truckService.getTrucksByBranch(branchId));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<TruckResponse>> getTrucksByStatus(@PathVariable TruckStatus status) {
        return ResponseEntity.ok(truckService.getTrucksByStatus(status));
    }

    @PostMapping("/{id}/arrival")
    public ResponseEntity<Void> recordArrival(@PathVariable Long id,
                                               @RequestParam Long branchId) {
        truckService.updateTruckArrival(id, branchId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/expense")
    public ResponseEntity<TruckExpense> addExpense(@Valid @RequestBody TruckExpenseRequest request) {
        TruckExpense expense = truckService.addExpense(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(expense);
    }
}
