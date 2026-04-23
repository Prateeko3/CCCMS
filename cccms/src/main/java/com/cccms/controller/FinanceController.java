package com.cccms.controller;

import com.cccms.dto.PaymentRequest;
import com.cccms.model.Branch;
import com.cccms.model.Payment;
import com.cccms.repository.PaymentRepository;
import com.cccms.service.BranchService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/finance")
@RequiredArgsConstructor
public class FinanceController {

    private final PaymentRepository paymentRepository;
    private final BranchService branchService;

    @PostMapping("/payment")
    public ResponseEntity<Payment> recordPayment(@Valid @RequestBody PaymentRequest request) {
        Branch branch = null;
        if (request.getBranchId() != null) {
            branch = branchService.getBranchById(request.getBranchId());
        }

        Payment payment = Payment.builder()
                .type(request.getType())
                .category(request.getCategory())
                .branch(branch)
                .amount(request.getAmount())
                .description(request.getDescription() != null ? request.getDescription() : "")
                .date(request.getDate())
                .referenceNumber(request.getReferenceNumber())
                .build();

        return ResponseEntity.status(HttpStatus.CREATED).body(paymentRepository.save(payment));
    }

    @GetMapping("/payments")
    public ResponseEntity<List<Payment>> getPayments(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return ResponseEntity.ok(paymentRepository.findByDateBetween(from, to));
    }

    @GetMapping("/payments/branch/{branchId}")
    public ResponseEntity<List<Payment>> getBranchPayments(
            @PathVariable Long branchId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return ResponseEntity.ok(paymentRepository.findByBranchIdAndDateBetween(branchId, from, to));
    }
}
