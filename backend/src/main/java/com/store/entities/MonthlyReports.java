
package com.store.entities;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import com.store.entities.enums.Months;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "monthly_reports")
@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class MonthlyReports {

    @Id
    @Column(name = "monthly_report_id", length = 50)
    private String monthlyReportId;

    @Column(name = "final_budget", nullable = false, precision = 15, scale = 2)
    private BigDecimal finalBudget;

    @Column(name = "month_expenses", nullable = false, precision = 15, scale = 2)
    private BigDecimal monthExpenses;

    @Column(name = "month_incomes", nullable = false, precision = 15, scale = 2)
    private BigDecimal monthIncomes;

    @Column(name = "month_net_incomes", nullable = false, precision = 15, scale = 2)
    private BigDecimal monthNetIncomes;

    @Enumerated(EnumType.STRING)
    @Column(name = "months", nullable = false)
    private Months month;

    @Column(name = "year", nullable = false)
    private Integer year;

    @Column(name = "reported_at", nullable = false, updatable = false)
    private LocalDateTime reportedAt;

    @Column(name = "updated_at", nullable = true, insertable = false)
    private LocalDateTime updatedAt;

    @ToString.Exclude
    @ManyToOne
    @JoinColumn(name = "reported_by", referencedColumnName = "user_id", nullable = false)
    private Users reportedBy;

    @ToString.Exclude
    @ManyToOne
    @JoinColumn(name = "store_id", referencedColumnName = "store_id", nullable = false)
    private Stores store;

    @PrePersist
    public void initializeDefaults() {
        if (this.reportedAt == null) {
            this.reportedAt = LocalDateTime.now();
        }
        if (this.monthlyReportId == null) {
            this.monthlyReportId = UUID.randomUUID().toString();
        }

    }
}
