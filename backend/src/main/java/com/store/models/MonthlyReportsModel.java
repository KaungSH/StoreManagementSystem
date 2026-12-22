package com.store.models;

import java.math.BigDecimal;

import com.store.entities.enums.Months;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@AllArgsConstructor @NoArgsConstructor
@Getter @Setter @ToString
public class MonthlyReportsModel {
    
    private String monthlyReportId;
    private BigDecimal finalBudget;
    private BigDecimal monthExpenses;
    private BigDecimal monthIncomes;
    private BigDecimal monthNetIncomes;
    private Months month;


}
