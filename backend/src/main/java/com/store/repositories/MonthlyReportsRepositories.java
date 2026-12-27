package com.store.repositories;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.store.entities.MonthlyReports;
import com.store.entities.Stores;
import com.store.entities.enums.Months;

public interface MonthlyReportsRepositories extends JpaRepository<MonthlyReports, String> {
    List<MonthlyReports> findAllByOrderByYearDescMonthAsc();
    List<MonthlyReports> findAllByStoreOrderByYearDescMonthAsc(Stores store);
    boolean existsByStoreAndMonthAndYear(Stores store, Months month, Integer year);
    boolean existsByStoreAndMonthAndYearAndMonthlyReportIdNot(Stores store, Months month, Integer year, String monthlyReportId);
}
