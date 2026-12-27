package com.store.controllers;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import com.store.models.MonthlyReportRequest;
import com.store.models.MonthlyReportsModel;
import com.store.services.MonthlyReportsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/monthly-reports")
@RequiredArgsConstructor
@Validated
@PreAuthorize("hasRole('OWNER')")
public class MonthlyReportsController {
	private final MonthlyReportsService service;

	@GetMapping
	public List<MonthlyReportsModel> list(@RequestParam(required = false) String storeId) {
		return service.list(storeId);
	}

	@PostMapping("/stores/{storeId}")
	public MonthlyReportsModel create(@AuthenticationPrincipal UserDetails principal, @PathVariable String storeId,
			@Valid @RequestBody MonthlyReportRequest request) {
		if (principal == null)
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authentication required");
		return service.create(principal.getUsername(), storeId, request);
	}

	@PutMapping("/{reportId}")
	public MonthlyReportsModel update(@PathVariable String reportId, @Valid @RequestBody MonthlyReportRequest request) {
		return service.update(reportId, request);
	}

	@DeleteMapping("/{reportId}")
	public void delete(@PathVariable String reportId) {
		service.delete(reportId);
	}
}
