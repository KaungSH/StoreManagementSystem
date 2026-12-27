package com.store.models;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@AllArgsConstructor @NoArgsConstructor
@Getter @Setter @ToString
public class AttendanceRecordsModel {

    private String attendanceRecordId;
    private LocalDateTime recoredAt;
    private LocalDateTime updatedAt;
    private LocalTime arrivedAt;
    private LocalTime leavedAt;
    private LocalDate date;
    private String userId;
    private String storeId;
    
}
