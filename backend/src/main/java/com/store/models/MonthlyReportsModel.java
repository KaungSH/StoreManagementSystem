package com.store.models;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import com.store.entities.enums.Months;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor @NoArgsConstructor @Getter @Setter
public class MonthlyReportsModel {
    private String monthlyReportId;
    private BigDecimal finalBudget;
    private BigDecimal monthExpenses;
    private BigDecimal monthIncomes;
    private BigDecimal monthNetIncomes;
    private Months month;
    private Integer year;
    private LocalDateTime reportedAt;
    private LocalDateTime updatedAt;
    private String reportedBy;
    private String storeId;
    private String storeName;
}
