package com.store.controllers;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.store.services.ReportPdfService;
import com.store.services.ReportsService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
@PreAuthorize("hasRole('OWNER')")
public class ReportsController {

    private final ReportsService reportsService;
    private final ReportPdfService reportPdfService;

    @GetMapping("/attendance")
    public List<Map<String, Object>> attendance(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) String storeId) {
        return reportsService.attendance(startDate, endDate, storeId);
    }

    @GetMapping("/salaries")
    public List<Map<String, Object>> salaries(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) String employeeId) {
        return reportsService.salaries(startDate, endDate, employeeId);
    }

    @GetMapping("/monthly")
    public List<Map<String, Object>> monthly(
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) String storeId) {
        return reportsService.monthlyReports(year, storeId);
    }
    

	@GetMapping("/attendance/pdf")
	public ResponseEntity<byte[]> attendancePdf(
	        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
	        LocalDate startDate,
	
	        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
	        LocalDate endDate,
	
	        @RequestParam(required = false)
	        String storeId) {
	
	    List<Map<String, Object>> rows =
	            reportsService.attendance(startDate, endDate, storeId);
	
	    byte[] pdf = reportPdfService.generatePdf(
	            "attendance_report.jrxml",
	            "Attendance Summary",
	            rows
	    );
	
	    return pdfResponse(pdf, "attendance-report.pdf");
	}
	
	
	@GetMapping("/salaries/pdf")
	public ResponseEntity<byte[]> salariesPdf(
	        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
	        LocalDate startDate,
	
	        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
	        LocalDate endDate,
	
	        @RequestParam(required = false)
	        String employeeId) {
	
	    List<Map<String, Object>> rows =
	            reportsService.salaries(startDate, endDate, employeeId);
	
	    byte[] pdf = reportPdfService.generatePdf(
	            "salary_report.jrxml",
	            "Salary Summary",
	            rows
	    );
	
	    return pdfResponse(pdf, "salary-report.pdf");
	}
	
	
	@GetMapping("/monthly/pdf")
	public ResponseEntity<byte[]> monthlyPdf(
	        @RequestParam(required = false)
	        Integer year,
	
	        @RequestParam(required = false)
	        String storeId) {
	
	    List<Map<String, Object>> rows =
	            reportsService.monthlyReports(year, storeId);
	
	    byte[] pdf = reportPdfService.generatePdf(
	            "monthly_report.jrxml",
	            "Monthly Financial Summary",
	            rows
	    );
	
	    return pdfResponse(pdf, "monthly-report.pdf");
	}
	
	
	private ResponseEntity<byte[]> pdfResponse(
	        byte[] pdf,
	        String filename) {
	
	    return ResponseEntity.ok()
	            .contentType(MediaType.APPLICATION_PDF)
	            .header(
	                    HttpHeaders.CONTENT_DISPOSITION,
	                    ContentDisposition.attachment()
	                            .filename(filename)
	                            .build()
	                            .toString()
	            )
	            .body(pdf);
	}

}
