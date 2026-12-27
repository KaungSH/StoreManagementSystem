package com.store.models;
import java.time.*;
import lombok.AllArgsConstructor; import lombok.Getter;
@Getter @AllArgsConstructor public class AttendanceRecordModel {
 private String attendanceRecordId; private LocalDateTime recordedAt; private LocalDateTime updatedAt;
 private LocalTime arrivedAt; private LocalTime leavedAt; private LocalDate date;
 private String userId; private String employeeName; private String storeId; private String storeName;
 public String getStatus(){return leavedAt==null?"OPENED":"CLOSED";}
}
