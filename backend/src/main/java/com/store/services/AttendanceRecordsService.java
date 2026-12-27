package com.store.services;
import java.time.*; import java.util.*;
import org.springframework.http.HttpStatus; import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.store.entities.*; import com.store.entities.enums.Role; import com.store.models.*;
import com.store.repositories.*; import lombok.RequiredArgsConstructor;
@Service @RequiredArgsConstructor public class AttendanceRecordsService {
 private final AttendanceRecordsRepository attendance; private final UsersRepository users; private final StoresRepository stores;
 @Transactional public List<AttendanceRecordModel> list(String email){
  for(AttendanceRecords previous:attendance.findAllByLeavedAtIsNullAndDateBefore(LocalDate.now())){
   previous.setLeavedAt(LocalTime.of(23,59));
   previous.setUpdatedAt(LocalDateTime.now());
   attendance.save(previous);
  }
  Users viewer=user(email); List<AttendanceRecords> rows;
  if(viewer.getRole()==Role.OWNER) rows=attendance.findAllByOrderByDateDescArrivedAtDesc();
  else if(viewer.getRole()==Role.MANAGER) {
   Stores managed=stores.findByManager(viewer).orElse(null);
   rows=managed==null?attendance.findAllByEmployeeOrderByDateDescArrivedAtDesc(viewer):attendance.findAllByStoreOrderByDateDescArrivedAtDesc(managed);
  } else rows=attendance.findAllByEmployeeOrderByDateDescArrivedAtDesc(viewer);
  return rows.stream().map(this::model).toList();
 }
 @Transactional public AttendanceRecordModel checkIn(String email,String storeId){
  Users employee=user(email); if(employee.getRole()==Role.OWNER)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Owners do not have staff attendance records.");
  if(!Boolean.TRUE.equals(employee.getIsActive())||Boolean.TRUE.equals(employee.getIsFired()))throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Only active employees can record attendance.");
  Stores store=stores.findById(storeId).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Store not found."));
  if(attendance.existsByEmployeeAndDateAndLeavedAtIsNull(employee,LocalDate.now()))throw new ResponseStatusException(HttpStatus.CONFLICT,"You already have an open attendance record for today.");
  AttendanceRecords r=new AttendanceRecords();r.setEmployee(employee);r.setStore(store);r.setDate(LocalDate.now());r.setArrivedAt(LocalTime.now());return model(attendance.save(r));
 }
 @Transactional public AttendanceRecordModel checkOut(String email){
  Users employee=user(email);AttendanceRecords r=attendance.findFirstByEmployeeAndDateAndLeavedAtIsNull(employee,LocalDate.now()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"No open attendance record found for today."));
  r.setLeavedAt(LocalTime.now());r.setUpdatedAt(LocalDateTime.now());return model(attendance.save(r));
 }
 @Transactional public AttendanceRecordModel update(String id,AttendanceRecordRequest q){
  AttendanceRecords r=attendance.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Attendance record not found."));
  Users e=users.findById(q.getEmployeeId()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Employee not found."));
  Stores s=stores.findById(q.getStoreId()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Store not found."));
  if(q.getLeavedAt()!=null&&q.getLeavedAt().isBefore(q.getArrivedAt()))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Leave time cannot be earlier than arrival time.");
  r.setEmployee(e);r.setStore(s);r.setDate(q.getDate());r.setArrivedAt(q.getArrivedAt());r.setLeavedAt(q.getLeavedAt());r.setUpdatedAt(LocalDateTime.now());return model(attendance.save(r));
 }
 @Transactional public void delete(String id){AttendanceRecords r=attendance.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Attendance record not found."));attendance.delete(r);}
 private Users user(String email){return users.findByEmail(email).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"User not found."));}
 private AttendanceRecordModel model(AttendanceRecords r){return new AttendanceRecordModel(r.getAttandenceRecordId(),r.getRecordedAt(),r.getUpdatedAt(),r.getArrivedAt(),r.getLeavedAt(),r.getDate(),r.getEmployee().getUserId(),r.getEmployee().getFullname(),r.getStore().getStoreId(),r.getStore().getName());}
}
