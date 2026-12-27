package com.store.services;

import java.util.List;
import java.util.Comparator;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.store.entities.MonthlyReports;
import com.store.entities.Stores;
import com.store.entities.Users;
import com.store.entities.enums.Role;
import com.store.models.MonthlyReportRequest;
import com.store.models.MonthlyReportsModel;
import com.store.repositories.MonthlyReportsRepositories;
import com.store.repositories.StoresRepository;
import com.store.repositories.UsersRepository;
import lombok.RequiredArgsConstructor;

@Service @RequiredArgsConstructor
public class MonthlyReportsService {
    private final MonthlyReportsRepositories reports;
    private final StoresRepository stores;
    private final UsersRepository users;

    @Transactional(readOnly = true)
    public List<MonthlyReportsModel> list(String storeId) {
        if (storeId == null || storeId.isBlank()) return reports.findAll().stream().sorted(Comparator.comparing(MonthlyReports::getYear).reversed().thenComparing(r -> r.getMonth().ordinal(), Comparator.reverseOrder())).map(this::toModel).toList();
        Stores store = findStore(storeId); return reports.findAllByStoreOrderByYearDescMonthAsc(store).stream().sorted(Comparator.comparing(MonthlyReports::getYear).reversed().thenComparing(r -> r.getMonth().ordinal(), Comparator.reverseOrder())).map(this::toModel).toList();
    }
    @Transactional
    public MonthlyReportsModel create(String email, String storeId, MonthlyReportRequest request) {
        Users owner = users.findByEmail(email).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Owner not found"));
        if (owner.getRole() != Role.OWNER || !Boolean.TRUE.equals(owner.getIsActive())) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only an active owner can create monthly reports");
        Stores store = findStore(storeId); validatePeriod(store, request, null);
        MonthlyReports report = new MonthlyReports(); apply(report, request); report.setStore(store); report.setReportedBy(owner);
        return toModel(reports.save(report));
    }
    @Transactional
    public MonthlyReportsModel update(String id, MonthlyReportRequest request) {
        MonthlyReports report = reports.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Monthly report not found"));
        validatePeriod(report.getStore(), request, id); apply(report, request); return toModel(reports.save(report));
    }
    @Transactional
    public void delete(String id) { MonthlyReports report = reports.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Monthly report not found")); reports.delete(report); }
    private Stores findStore(String id) { return stores.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Store not found")); }
    private void validatePeriod(Stores store, MonthlyReportRequest r, String currentId) {
        boolean exists = currentId == null ? reports.existsByStoreAndMonthAndYear(store, r.getMonth(), r.getYear()) : reports.existsByStoreAndMonthAndYearAndMonthlyReportIdNot(store, r.getMonth(), r.getYear(), currentId);
        if (exists) throw new ResponseStatusException(HttpStatus.CONFLICT, "A report already exists for this store and month/year");
    }
    private void apply(MonthlyReports m, MonthlyReportRequest r) { m.setFinalBudget(r.getFinalBudget()); m.setMonthExpenses(r.getMonthExpenses()); m.setMonthIncomes(r.getMonthIncomes()); m.setMonthNetIncomes(r.getMonthNetIncomes()); m.setMonth(r.getMonth()); m.setYear(r.getYear()); }
    private MonthlyReportsModel toModel(MonthlyReports m) { return new MonthlyReportsModel(m.getMonthlyReportId(), m.getFinalBudget(), m.getMonthExpenses(), m.getMonthIncomes(), m.getMonthNetIncomes(), m.getMonth(), m.getYear(), m.getReportedAt(), m.getUpdatedAt(), m.getReportedBy() == null ? null : m.getReportedBy().getFullname(), m.getStore().getStoreId(), m.getStore().getName()); }
}
