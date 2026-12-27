package com.store.controllers;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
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
    @PreAuthorize("hasAnyRole('MANAGER','OWNER')")
    public ResponseEntity<APIResponse<ItemResponseModel>> create(@RequestBody ItemRequestModel request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(APIResponseBuilder.success(201, "Item created", itemService.createItem(request)));
    }
    @GetMapping("/store/{storeId}")
    @PreAuthorize("hasAnyRole('STAFF','MANAGER','OWNER')")
    public ResponseEntity<APIResponse<List<ItemResponseModel>>> list(@PathVariable String storeId) {
        return ResponseEntity.ok(APIResponseBuilder.success(200, "Items loaded", itemService.getStoreItems(storeId)));
    }
    @PutMapping("/{itemId}")
    @PreAuthorize("hasAnyRole('MANAGER','OWNER')")
    public ResponseEntity<APIResponse<ItemResponseModel>> update(@PathVariable String itemId, @RequestBody ItemRequestModel request) {
        return ResponseEntity.ok(APIResponseBuilder.success(200, "Item updated", itemService.updateItem(itemId, request)));
    }
    @PostMapping("/{itemId}/restock")
    @PreAuthorize("hasAnyRole('STAFF','MANAGER','OWNER')")
    public ResponseEntity<APIResponse<ItemResponseModel>> restock(@PathVariable String itemId, @RequestParam int amount) {
        return ResponseEntity.ok(APIResponseBuilder.success(200, "Item restocked", itemService.restockItem(itemId, amount)));
    }
    @PostMapping("/{itemId}/sell")
    @PreAuthorize("hasAnyRole('STAFF','MANAGER','OWNER')")
    public ResponseEntity<APIResponse<ItemResponseModel>> sell(@PathVariable String itemId, @RequestParam int amount) {
        return ResponseEntity.ok(APIResponseBuilder.success(200, "Item sold", itemService.sellItem(itemId, amount)));
    }
    @DeleteMapping("/{itemId}")
    @PreAuthorize("hasAnyRole('MANAGER','OWNER')")
    public ResponseEntity<APIResponse<Void>> delete(@PathVariable String itemId) {
        itemService.deleteItem(itemId);
        return ResponseEntity.ok(APIResponseBuilder.success(200, "Item deactivated", null));
    }
}
