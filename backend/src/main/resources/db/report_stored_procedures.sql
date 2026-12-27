-- Run this script once against jwtstoredb after the JPA tables have been created.
-- MySQL 8.x

DROP PROCEDURE IF EXISTS sp_attendance_report;
DROP PROCEDURE IF EXISTS sp_salary_report;
DROP PROCEDURE IF EXISTS sp_monthly_reports_report;

DELIMITER $$

CREATE PROCEDURE sp_attendance_report(
    IN p_start_date DATE,
    IN p_end_date DATE,
    IN p_store_id VARCHAR(50)
)
BEGIN
    SELECT
        ar.store_id AS storeId,
        s.name AS storeName,
        ar.employee_id AS employeeId,
        u.fullname AS employeeName,
        COUNT(*) AS attendanceDays,
        SUM(CASE WHEN ar.leaved_at IS NOT NULL THEN 1 ELSE 0 END) AS completedDays,
        SUM(CASE WHEN ar.leaved_at IS NULL THEN 1 ELSE 0 END) AS openRecords,
        COALESCE(SUM(
            CASE
                WHEN ar.leaved_at IS NOT NULL
                THEN TIMESTAMPDIFF(MINUTE, ar.arrived_at, ar.leaved_at)
                ELSE 0
            END
        ), 0) AS totalWorkedMinutes
    FROM attandence_records ar
    INNER JOIN users u ON u.user_id = ar.employee_id
    INNER JOIN stores s ON s.store_id = ar.store_id
    WHERE ar.date BETWEEN p_start_date AND p_end_date
      AND (p_store_id IS NULL OR ar.store_id = p_store_id)
    GROUP BY ar.store_id, s.name, ar.employee_id, u.fullname
    ORDER BY s.name, u.fullname;
END$$

CREATE PROCEDURE sp_salary_report(
    IN p_start_date DATE,
    IN p_end_date DATE,
    IN p_employee_id VARCHAR(50)
)
BEGIN
    SELECT
        sr.issued_to AS employeeId,
        employee.fullname AS employeeName,
        COUNT(*) AS salaryRecordCount,
        COALESCE(SUM(sr.amount), 0.00) AS totalSalaryAmount,
        MIN(DATE(sr.issued_at)) AS firstIssuedDate,
        MAX(DATE(sr.issued_at)) AS latestIssuedDate
    FROM salary_records sr
    INNER JOIN users employee ON employee.user_id = sr.issued_to
    WHERE DATE(sr.issued_at) BETWEEN p_start_date AND p_end_date
      AND (p_employee_id IS NULL OR sr.issued_to = p_employee_id)
    GROUP BY sr.issued_to, employee.fullname
    ORDER BY employee.fullname;
END$$

CREATE PROCEDURE sp_monthly_reports_report(
    IN p_year INT,
    IN p_store_id VARCHAR(50)
)
BEGIN
    SELECT
        mr.monthly_report_id AS monthlyReportId,
        mr.store_id AS storeId,
        s.name AS storeName,
        mr.months AS month,
        mr.year,
        mr.final_budget AS finalBudget,
        mr.month_expenses AS monthExpenses,
        mr.month_incomes AS monthIncomes,
        mr.month_net_incomes AS monthNetIncomes,
        mr.reported_at AS reportedAt,
        reporter.fullname AS reportedBy
    FROM monthly_reports mr
    INNER JOIN stores s ON s.store_id = mr.store_id
    INNER JOIN users reporter ON reporter.user_id = mr.reported_by
    WHERE (p_year IS NULL OR mr.year = p_year)
      AND (p_store_id IS NULL OR mr.store_id = p_store_id)
    ORDER BY mr.year DESC,
        FIELD(mr.months, 'JAN', 'FEB', 'MAR', 'APR',
              'MAY', 'JUN', 'JUL', 'AUG', 'SEP',
              'OCT', 'NOV', 'DEC'),
        s.name;
END$$

DELIMITER ;
