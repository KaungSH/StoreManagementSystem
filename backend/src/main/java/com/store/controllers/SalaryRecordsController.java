package com.store.controllers;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import com.store.models.SalaryRecordCreateRequest;
import com.store.models.SalaryRecordsModel;
import com.store.models.SalaryRecordUpdateRequest;
import com.store.services.SalaryRecordsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/salary-records")
@RequiredArgsConstructor
@Validated
public class SalaryRecordsController {
    private final SalaryRecordsService salaryRecordsService;

    @GetMapping
    @PreAuthorize("hasRole('OWNER')")
    public List<SalaryRecordsModel> list() {
        return salaryRecordsService.getAllRecords();
    }

    @PutMapping("/{recordId}")
    @PreAuthorize("hasRole('OWNER')")
    public SalaryRecordsModel update(@PathVariable String recordId, @Valid @RequestBody SalaryRecordUpdateRequest request) {
        return salaryRecordsService.updateRecord(recordId, request);
    }

    @DeleteMapping("/{recordId}")
    @PreAuthorize("hasRole('OWNER')")
    public void delete(@PathVariable String recordId) {
        salaryRecordsService.deleteRecord(recordId);
    }

    @PostMapping
    @PreAuthorize("hasRole('OWNER')")
    public SalaryRecordsModel create(@AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody SalaryRecordCreateRequest request) {
        if (userDetails == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authentication required");
        return salaryRecordsService.createRecord(userDetails.getUsername(), request);
    }
}
