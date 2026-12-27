package com.store.models;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@ToString
public class SalaryRecordsModel {
    private String salaryRecordId;
    private BigDecimal amount;
    private LocalDateTime issuedAt;
    private LocalDateTime recordedAt;
    private LocalDateTime updatedAt;
    private String issuedBy;
    private String issuedTo;
}
