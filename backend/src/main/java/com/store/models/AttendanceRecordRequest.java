package com.store.models;
import java.time.LocalDate;
import java.time.LocalTime;
import jakarta.validation.constraints.*;
import lombok.Getter; import lombok.Setter;
@Getter @Setter public class AttendanceRecordRequest {
 @NotBlank private String employeeId; @NotBlank private String storeId; @NotNull private LocalDate date;
 @NotNull private LocalTime arrivedAt; private LocalTime leavedAt;
}
