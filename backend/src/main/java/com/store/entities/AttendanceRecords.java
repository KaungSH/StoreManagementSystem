
package com.store.entities;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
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
@Table(name = "attandence_records")
@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class AttendanceRecords {

    @Id
    @Column(name = "attandence_record_id", length = 50)
    private String attandenceRecordId;

    @Column(name = "recorded_at", nullable = false, updatable = false)
    private LocalDateTime recordedAt;

    @Column(name = "updated_at", nullable = true, insertable = false)
    private LocalDateTime updatedAt;

    @Column(name = "arrived_at", nullable = false)
    private LocalTime arrivedAt;

    @Column(name = "leaved_at", nullable = true, insertable = false)
    private LocalTime leavedAt;

    @Column(name = "date", nullable = false)
    private LocalDate date;

    @ToString.Exclude
    @ManyToOne
    @JoinColumn(name = "employee_id", referencedColumnName = "user_id", nullable = false)
    private Users employee;

    @ToString.Exclude
    @ManyToOne
    @JoinColumn(name = "store_id", referencedColumnName = "store_id", nullable = false)
    private Stores store;

    @PrePersist
    public void initializeDefaults() {

        if (this.attandenceRecordId == null) {
            this.attandenceRecordId = UUID.randomUUID().toString();
        }

        if (this.recordedAt == null) {
            this.recordedAt = LocalDateTime.now();
        }

        if (this.arrivedAt == null) {
            this.arrivedAt = LocalTime.now();
        }

        if (this.date == null) {
            this.date = LocalDate.now();
        }
    }
}
