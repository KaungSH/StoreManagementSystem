package com.store.controllers; // replace with your actual controller package

import java.math.BigDecimal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.store.entities.Stores;
import com.store.entities.Users;
import com.store.models.StoresModel;
import com.store.repositories.StoresRepository;
import com.store.repositories.UsersRepository;

@RestController
@RequestMapping("/api/owner/stores")
public class StoreController {

    private final StoresRepository storesRepository;
    private final UsersRepository usersRepository;

    public StoreController(StoresRepository storesRepository, UsersRepository usersRepository) {
        this.storesRepository = storesRepository;
        this.usersRepository = usersRepository;
    }

    @GetMapping
    public ResponseEntity<List<StoresModel>> listStores() {
        List<StoresModel> list = storesRepository.findAll().stream()
                .map(this::toModel)
                .toList();
        return ResponseEntity.ok(list);
    }

    @PostMapping
    public ResponseEntity<StoresModel> createStore(@RequestBody StoresModel req) {
        if (req.getName() == null || req.getName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Store name is required");
        }
        if (req.getLocation() == null || req.getLocation().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Store location is required");
        }
        if (req.getManagerId() == null || req.getManagerId().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Manager is required to create a store");
        }

        Users manager = usersRepository.findById(req.getManagerId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Manager not found"));

        Stores store = new Stores();
        store.setName(req.getName().trim());
        store.setLocation(req.getLocation().trim());
        store.setBudget(req.getBudget() != null ? req.getBudget() : BigDecimal.ZERO);
        store.setManager(manager);

        Stores saved = storesRepository.save(store);
        return ResponseEntity.status(HttpStatus.CREATED).body(toModel(saved));
    }

    private StoresModel toModel(Stores s) {
        return new StoresModel(
                s.getStoreId(),
                s.getName(),
                s.getLocation(),
                s.getBudget(),
                s.getManager() != null ? s.getManager().getUserId() : null
        );
    }
}
