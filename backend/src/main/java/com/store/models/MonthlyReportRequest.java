package com.store.models;

import java.math.BigDecimal;
import com.store.entities.enums.Months;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class MonthlyReportRequest {
    @NotNull @DecimalMin("0.00") private BigDecimal finalBudget;
    @NotNull @DecimalMin("0.00") private BigDecimal monthExpenses;
    @NotNull @DecimalMin("0.00") private BigDecimal monthIncomes;
    @NotNull @DecimalMin("-9999999999999.99") private BigDecimal monthNetIncomes;
    @NotNull private Months month;
    @NotNull @Min(2000) @Max(9999) private Integer year;
}
