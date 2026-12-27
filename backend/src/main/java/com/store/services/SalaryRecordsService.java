package com.store.services;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.store.entities.SalaryRecords;
import com.store.entities.Users;
import com.store.entities.enums.Role;
import com.store.models.SalaryRecordCreateRequest;
import com.store.models.SalaryRecordsModel;
import com.store.models.SalaryRecordUpdateRequest;
import com.store.repositories.SalaryRecordsRepository;
import com.store.repositories.UsersRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SalaryRecordsService {
    private final SalaryRecordsRepository salaryRecordsRepository;
    private final UsersRepository usersRepository;

    @Transactional(readOnly = true)
    public List<SalaryRecordsModel> getAllRecords() {
        return salaryRecordsRepository.findAllByOrderByIssuedAtDesc().stream().map(this::toModel).toList();
    }

    @Transactional
    public SalaryRecordsModel createRecord(String ownerEmail, SalaryRecordCreateRequest request) {
        Users owner = usersRepository.findByEmail(ownerEmail)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Owner account not found"));
        if (owner.getRole() != Role.OWNER || !Boolean.TRUE.equals(owner.getIsActive())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only an active owner can issue salary records");
        }
        Users employee = usersRepository.findById(request.getIssuedTo())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Employee not found"));
        if (employee.getRole() != Role.STAFF && employee.getRole() != Role.MANAGER) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Salary records can only be issued to staff or managers");
        }
        if (!Boolean.TRUE.equals(employee.getIsActive()) || Boolean.TRUE.equals(employee.getIsFired())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Salary records can only be issued to active employees");
        }
        if (request.getAmount() == null || request.getAmount().signum() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Salary record amount must be greater than zero");
        }
        SalaryRecords record = new SalaryRecords();
        record.setAmount(request.getAmount());
        record.setIssuedAt(LocalDateTime.now());
        record.setIssuedBy(owner);
        record.setIssuedTo(employee);
        return toModel(salaryRecordsRepository.save(record));
    }

    @Transactional
    public SalaryRecordsModel updateRecord(String recordId, SalaryRecordUpdateRequest request) {
        SalaryRecords record = salaryRecordsRepository.findById(recordId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Salary record not found"));
        if (request.getAmount() == null || request.getAmount().signum() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Salary record amount must be greater than zero");
        }
        record.setAmount(request.getAmount());
        return toModel(salaryRecordsRepository.save(record));
    }

    @Transactional
    public void deleteRecord(String recordId) {
        SalaryRecords record = salaryRecordsRepository.findById(recordId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Salary record not found"));
        salaryRecordsRepository.delete(record);
    }

    private SalaryRecordsModel toModel(SalaryRecords record) {
        return new SalaryRecordsModel(record.getSalaryRecordId(), record.getAmount(), record.getIssuedAt(),
            record.getRecordedAt(), record.getUpdatedAt(),
            record.getIssuedBy() == null ? null : record.getIssuedBy().getFullname(),
            record.getIssuedTo() == null ? null : record.getIssuedTo().getFullname());
    }
}
