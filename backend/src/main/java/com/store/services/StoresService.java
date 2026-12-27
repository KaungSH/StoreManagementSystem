package com.store.services;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.store.entities.Stores;
import com.store.entities.Users;
import com.store.entities.enums.Role;
import com.store.models.StoreRequest;
import com.store.models.StoresModel;
import com.store.repositories.MonthlyReportsRepositories;
import com.store.repositories.StoresRepository;
import com.store.repositories.UsersRepository;
import lombok.RequiredArgsConstructor;

@Service @RequiredArgsConstructor
public class StoresService {
    private final StoresRepository storesRepository;
    private final UsersRepository usersRepository;
    private final MonthlyReportsRepositories reportsRepository;

    @Transactional(readOnly = true)
    public List<StoresModel> list() { return storesRepository.findAllByOrderByNameAsc().stream().map(this::toModel).toList(); }

    @Transactional
    public StoresModel create(StoreRequest request) {
        if (storesRepository.findByName(request.getName().trim()).isPresent()) throw new ResponseStatusException(HttpStatus.CONFLICT, "A store with this name already exists");
        if (storesRepository.findByLocation(request.getLocation().trim()).isPresent()) throw new ResponseStatusException(HttpStatus.CONFLICT, "A store with this location already exists");
        Stores store = new Stores(); apply(store, request); return toModel(storesRepository.save(store));
    }

    @Transactional
    public StoresModel update(String id, StoreRequest request) {
        Stores store = storesRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Store not found"));
        if (storesRepository.existsByNameAndStoreIdNot(request.getName().trim(), id)) throw new ResponseStatusException(HttpStatus.CONFLICT, "A store with this name already exists");
        if (storesRepository.existsByLocationAndStoreIdNot(request.getLocation().trim(), id)) throw new ResponseStatusException(HttpStatus.CONFLICT, "A store with this location already exists");
        apply(store, request); return toModel(storesRepository.save(store));
    }

    private void apply(Stores store, StoreRequest request) {
        store.setName(request.getName().trim()); store.setLocation(request.getLocation().trim()); store.setBudget(request.getBudget());
        String managerId = request.getManagerId();
        if (managerId == null || managerId.isBlank()) { store.setManager(null); return; }
        Users manager = usersRepository.findById(managerId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Manager not found"));
        if (manager.getRole() != Role.MANAGER || !Boolean.TRUE.equals(manager.getIsActive()) || Boolean.TRUE.equals(manager.getIsFired())) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Select an active manager");
        store.setManager(manager);
    }

    @Transactional
    public void delete(String id) {
        Stores store = storesRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Store not found"));
        if (!reportsRepository.findAllByStoreOrderByYearDescMonthAsc(store).isEmpty()) throw new ResponseStatusException(HttpStatus.CONFLICT, "Delete this store's monthly reports before deleting the store");
        storesRepository.delete(store);
    }

    private StoresModel toModel(Stores s) { return new StoresModel(s.getStoreId(), s.getName(), s.getLocation(), s.getBudget(), s.getManager() == null ? null : s.getManager().getUserId()); }
}
