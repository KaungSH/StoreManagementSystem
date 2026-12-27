package com.store.models;

import java.math.BigDecimal;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor
public class SalaryRecordUpdateRequest {
    @NotNull(message = "Salary amount is required")
    @DecimalMin(value = "0.01", message = "Salary record amount must be greater than zero")
    private BigDecimal amount;
}
