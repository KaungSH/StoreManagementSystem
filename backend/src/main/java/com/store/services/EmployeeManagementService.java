package com.store.services;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.store.entities.Users;
import com.store.entities.enums.Role;
import com.store.models.UsersModel;
import com.store.repositories.UsersRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EmployeeManagementService {

    private final UsersRepository usersRepository;
    private final PasswordEncoder passwordEncoder;

    public List<UsersModel> listEmployees() {
        return usersRepository.findAll()
                .stream()
                .filter(user -> user.getRole() == Role.STAFF)
                .map(this::toSafeModel)
                .toList();
    }

    @Transactional
    public UsersModel hireEmployee(UsersModel request) {
        if (request.getEmail() == null || request.getEmail().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email is required");
        }
        if (request.getPassword() == null || request.getPassword().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password is required");
        }
        if (usersRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already in use");
        }

        Users employee = new Users();
        employee.setFullName(request.getFullname());
        employee.setEmail(request.getEmail());
        employee.setPassword(passwordEncoder.encode(request.getPassword()));
        employee.setProfileImgPath(request.getProfileImgPath());
        employee.setSalary(request.getSalary() != null ? request.getSalary() : BigDecimal.ZERO);
        employee.setRole(Role.STAFF);

        return toSafeModel(usersRepository.save(employee));
    }

    @Transactional
    public void fireEmployee(String userId) {
        Users employee = usersRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Employee not found"));

        if (employee.getRole() != Role.STAFF) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only STAFF accounts can be fired here");
        }

        usersRepository.delete(employee);
    }

    private UsersModel toSafeModel(Users user) {
        return new UsersModel(
                user.getUserId(),
                user.getFullName(),
                user.getEmail(),
                null, // Never send the password hash back to React
                user.getProfileImgPath(),
                user.getSalary(),
                user.getRole()
        );
    }
}
