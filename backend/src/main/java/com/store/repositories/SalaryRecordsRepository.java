package com.store.repositories;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.store.entities.SalaryRecords;
import com.store.entities.Users;

public interface SalaryRecordsRepository extends JpaRepository<SalaryRecords, String> {
    List<SalaryRecords> findAllByOrderByIssuedAtDesc();
    List<SalaryRecords> findAllByIssuedToOrderByIssuedAtDesc(Users issuedTo);
    List<SalaryRecords> findAllByIssuedByOrderByIssuedAtDesc(Users issuedBy);

    // Retained for compatibility with code that expects a single matching record.
    Optional<SalaryRecords> findByIssuedTo(Users issuedTo);
    Optional<SalaryRecords> findByIssuedBy(Users issuedBy);
}
