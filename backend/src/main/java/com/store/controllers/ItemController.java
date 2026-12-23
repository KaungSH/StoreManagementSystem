package com.store.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.store.models.ItemRequestModel;
import com.store.models.ItemResponseModel;
import com.store.response.APIResponse;
import com.store.response.APIResponseBuilder;
import com.store.services.ItemService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/items")
@RequiredArgsConstructor
public class ItemController {

    private final ItemService itemService;

    @PostMapping
    @PreAuthorize("hasAnyRole('MANAGER', 'OWNER')")
    public ResponseEntity<APIResponse<ItemResponseModel>> createItem(@RequestBody ItemRequestModel request) {
        ItemResponseModel created = itemService.createItem(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(APIResponseBuilder.success(HttpStatus.CREATED.value(), "Item created", created));
    }

    @GetMapping("/store/{storeId}")
    @PreAuthorize("hasAnyRole('STAFF', 'MANAGER', 'OWNER')")
    public ResponseEntity<APIResponse<List<ItemResponseModel>>> getStoreItems(@PathVariable String storeId) {
        List<ItemResponseModel> items = itemService.getStoreItems(storeId);
        return ResponseEntity.ok(APIResponseBuilder.success(HttpStatus.OK.value(), "Items loaded", items));
    }

    @PostMapping("/{itemId}/restock")
    @PreAuthorize("hasAnyRole('STAFF', 'MANAGER', 'OWNER')")
    public ResponseEntity<APIResponse<ItemResponseModel>> restockItem(
            @PathVariable String itemId,
            @RequestParam int amount) {
        ItemResponseModel updated = itemService.restockItem(itemId, amount);
        return ResponseEntity.ok(APIResponseBuilder.success(HttpStatus.OK.value(), "Item restocked", updated));
    }

    @PostMapping("/{itemId}/sell")
    @PreAuthorize("hasAnyRole('STAFF', 'MANAGER', 'OWNER')")
    public ResponseEntity<APIResponse<ItemResponseModel>> sellItem(
            @PathVariable String itemId,
            @RequestParam int amount) {
        ItemResponseModel updated = itemService.sellItem(itemId, amount);
        return ResponseEntity.ok(APIResponseBuilder.success(HttpStatus.OK.value(), "Item sold", updated));
    }
}
