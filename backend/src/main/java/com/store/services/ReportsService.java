package com.store.services;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ReportsService {

    private final JdbcTemplate jdbcTemplate;

    @Transactional(readOnly = true)
    public List<Map<String, Object>> attendance(LocalDate startDate, LocalDate endDate, String storeId) {
        validateRange(startDate, endDate);
        return jdbcTemplate.queryForList(
            "CALL sp_attendance_report(?, ?, ?)",
            startDate, endDate, blankToNull(storeId)
        );
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> salaries(LocalDate startDate, LocalDate endDate, String employeeId) {
        validateRange(startDate, endDate);
        return jdbcTemplate.queryForList(
            "CALL sp_salary_report(?, ?, ?)",
            startDate, endDate, blankToNull(employeeId)
        );
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> monthlyReports(Integer year, String storeId) {
        if (year != null && (year < 2000 || year > 2100)) {
            throw new IllegalArgumentException("Year must be between 2000 and 2100.");
        }
        return jdbcTemplate.queryForList(
            "CALL sp_monthly_reports_report(?, ?)",
            year, blankToNull(storeId)
        );
    }

    private void validateRange(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException("Both startDate and endDate are required.");
        }
        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("startDate cannot be after endDate.");
        }
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }
}
