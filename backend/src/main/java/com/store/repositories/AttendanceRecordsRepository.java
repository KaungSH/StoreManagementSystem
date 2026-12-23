package com.store.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.store.entities.AttendanceRecords;
import com.store.entities.Stores;
import com.store.entities.Users;

import java.time.LocalDate;

public interface AttendanceRecordsRepository extends JpaRepository<AttendanceRecords, String>{

    public Optional<AttendanceRecords> findByEmployee(Users employee);
    public Optional<AttendanceRecords> findByDate(LocalDate date);
    public Optional<AttendanceRecords> findByStore(Stores store);

}
