
package com.store.entities;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
@Table(name = "salary_records")
@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class SalaryRecords {

    @Id
    @Column(name = "salary_record_id", length = 50)
    private String salaryRecordId;

    @Column(name = "amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    @Column(name = "issued_at", nullable = false)
    private LocalDateTime issuedAt;

    @Column(name = "recorded_at", nullable = false, updatable = false)
    private LocalDateTime recordedAt;

    @Column(name = "updated_at", nullable = true, insertable = false)
    private LocalDateTime updatedAt;

    @ToString.Exclude
    @ManyToOne
    @JoinColumn(name = "issued_by", referencedColumnName = "user_id", nullable = false)
    private Users issuedBy;

    @ToString.Exclude
    @ManyToOne
    @JoinColumn(name = "issued_to", referencedColumnName = "user_id", nullable = false)
    private Users issuedTo;

    @PrePersist
    public void initializeDefaults() {
        if (this.salaryRecordId == null) {
            this.salaryRecordId = UUID.randomUUID().toString();
        }

        if (this.amount == null) {
            this.amount = BigDecimal.ZERO;
        }

        if (this.recordedAt == null) {
            this.recordedAt = LocalDateTime.now();
        }
    }
}
