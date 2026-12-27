package com.store.repositories;
import java.time.LocalDate; import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
import com.store.entities.*;
public interface AttendanceRecordsRepository extends JpaRepository<AttendanceRecords,String>{
 List<AttendanceRecords> findAllByOrderByDateDescArrivedAtDesc();
 List<AttendanceRecords> findAllByLeavedAtIsNullAndDateBefore(LocalDate date);
 List<AttendanceRecords> findAllByEmployeeOrderByDateDescArrivedAtDesc(Users employee);
 Optional<AttendanceRecords> findFirstByEmployeeAndDateAndLeavedAtIsNull(Users employee,LocalDate date);
 List<AttendanceRecords> findAllByStoreOrderByDateDescArrivedAtDesc(com.store.entities.Stores store);
 boolean existsByEmployeeAndDateAndLeavedAtIsNull(Users employee,LocalDate date);
}
