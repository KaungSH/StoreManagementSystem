package com.store.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.store.entities.MonthlyReports;
import com.store.entities.Stores;

import com.store.entities.enums.Months;

public interface MonthlyReportsRepositories extends JpaRepository<MonthlyReports, String>{

    public Optional<MonthlyReports> findByStore(Stores store);
    public Optional<MonthlyReports> findByMonth(Months month);
    public Optional<MonthlyReports> findByYear(Integer year);
    
}
