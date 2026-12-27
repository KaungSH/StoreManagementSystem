package com.store.controllers;

import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import com.store.models.*;
import com.store.services.AttendanceRecordsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/attendance-records")
@RequiredArgsConstructor
public class AttendanceRecordsController {
	private final AttendanceRecordsService service;

	@GetMapping
	public List<AttendanceRecordModel> list(@AuthenticationPrincipal UserDetails user) {
		return service.list(user.getUsername());
	}

	@PostMapping("/check-in/{storeId}")
	public AttendanceRecordModel checkIn(@AuthenticationPrincipal UserDetails user, @PathVariable String storeId) {
		return service.checkIn(user.getUsername(), storeId);
	}

	@PostMapping("/check-out")
	public AttendanceRecordModel checkOut(@AuthenticationPrincipal UserDetails user) {
		return service.checkOut(user.getUsername());
	}

	@PutMapping("/{id}")
	@PreAuthorize("hasRole('OWNER')")
	public AttendanceRecordModel update(@PathVariable String id, @Valid @RequestBody AttendanceRecordRequest request) {
		return service.update(id, request);
	}

	@DeleteMapping("/{id}")
	@PreAuthorize("hasRole('OWNER')")
	public void delete(@PathVariable String id) {
		service.delete(id);
	}
}
