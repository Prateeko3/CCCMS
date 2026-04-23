package com.cccms.dto;

import com.cccms.model.PaymentCategory;
import com.cccms.model.PaymentType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

import java.time.LocalDate;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class PaymentRequest {

    @NotNull(message = "Payment type is required")
    private PaymentType type;

    @NotNull(message = "Payment category is required")
    private PaymentCategory category;

    private Long branchId;

    @NotNull(message = "Amount is required")
    @Positive(message = "Amount must be positive")
    private Double amount;

    private String description;

    @NotNull(message = "Date is required")
    private LocalDate date;

    private String referenceNumber;
}
