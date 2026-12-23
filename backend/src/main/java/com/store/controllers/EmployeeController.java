package com.store.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.store.models.UsersModel;
import com.store.response.APIResponse;
import com.store.response.APIResponseBuilder;
import com.store.services.EmployeeManagementService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/manager/employees")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('MANAGER', 'OWNER')")
public class EmployeeController {

    private final EmployeeManagementService employeeManagementService;

    @GetMapping
    public ResponseEntity<APIResponse<List<UsersModel>>> listEmployees() {
        List<UsersModel> employees = employeeManagementService.listEmployees();
        return ResponseEntity.ok(APIResponseBuilder.success(HttpStatus.OK.value(), "Employees loaded", employees));
    }

    @PostMapping
    public ResponseEntity<APIResponse<UsersModel>> hireEmployee(@RequestBody UsersModel request) {
        UsersModel hired = employeeManagementService.hireEmployee(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(APIResponseBuilder.success(HttpStatus.CREATED.value(), "Employee hired", hired));
    }

    @DeleteMapping("/{userId}")
    public ResponseEntity<APIResponse<Void>> fireEmployee(@PathVariable String userId) {
        employeeManagementService.fireEmployee(userId);
        return ResponseEntity.ok(APIResponseBuilder.success(HttpStatus.OK.value(), "Employee fired", null));
    }
}
