package com.store.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.store.entities.SalaryRecords;
import com.store.entities.Users;

public interface SalaryRecordsRepository extends JpaRepository<SalaryRecords, String>{

    public Optional<SalaryRecords> findByIssuedTo(Users issuedTo);
    public Optional<SalaryRecords> findByIssuedBy(Users issuedBy);
    
}
