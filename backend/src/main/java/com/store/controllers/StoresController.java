package com.store.controllers;

import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import com.store.models.StoreRequest;
import com.store.models.StoresModel;
import com.store.services.StoresService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/stores")
@RequiredArgsConstructor
@Validated
public class StoresController {
	private final StoresService storesService;

	@GetMapping
	public List<StoresModel> list() {
		return storesService.list();
	}

	@PostMapping
	@PreAuthorize("hasRole('OWNER')")
	public StoresModel create(@Valid @RequestBody StoreRequest request) {
		return storesService.create(request);
	}

	@PutMapping("/{storeId}")
	@PreAuthorize("hasRole('OWNER')")
	public StoresModel update(@PathVariable String storeId, @Valid @RequestBody StoreRequest request) {
		return storesService.update(storeId, request);
	}

	@DeleteMapping("/{storeId}")
	@PreAuthorize("hasRole('OWNER')")
	public void delete(@PathVariable String storeId) {
		storesService.delete(storeId);
	}
}
