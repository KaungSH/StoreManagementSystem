package com.store.controllers;

import java.io.IOException;
import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import com.store.models.UserProfileResponse;
import com.store.models.UsersEditModel;
import com.store.models.UsersModel;
import com.store.services.UsersService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UsersService service;

    @GetMapping("/list")
    @PreAuthorize("hasRole('OWNER')")
    public List<UsersModel> list() {
        return service.getEmployees();
    }

    @GetMapping("/fired")
    @PreAuthorize("hasRole('OWNER')")
    public List<UsersModel> fired() {
        return service.getFiredEmployees();
    }

    @PutMapping("/{userId}/role")
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<String> changeRole(@PathVariable String userId, @RequestBody UsersEditModel model) {
        model.setUserId(userId);
        service.changeRole(model);
        return ResponseEntity.ok("Employee role updated.");
    }

    @PutMapping("/{userId}/pay")
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<String> changePay(@PathVariable String userId, @RequestBody UsersEditModel model) {
        model.setUserId(userId);
        service.changeSalary(model);
        return ResponseEntity.ok("Employee pay updated.");
    }

    @PutMapping("/{userId}/fire")
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<String> fire(@PathVariable String userId) {
        service.fireEmployee(userId);
        return ResponseEntity.ok("Employee marked as fired.");
    }

    @PutMapping("/{userId}/rehire")
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<String> rehire(@PathVariable String userId) {
        service.rehireEmployee(userId);
        return ResponseEntity.ok("Employee rehired.");
    }

    @GetMapping("/me")
    public ResponseEntity<UserProfileResponse> getMyProfile(@AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(service.getMyProfile(userDetails.getUsername()));
    }

    @PutMapping(value = "/me", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<UserProfileResponse> selfUpdate(@AuthenticationPrincipal UserDetails userDetails,
            @ModelAttribute UsersEditModel model) throws IOException {
        return ResponseEntity.ok(service.selfUpdate(userDetails.getUsername(), model));
    }
}
