package com.store.services;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.store.entities.Items;
import com.store.entities.Stores;
import com.store.models.ItemRequestModel;
import com.store.models.ItemResponseModel;
import com.store.repositories.ItemsRepository;
import com.store.repositories.StoresRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ItemService {

    private final ItemsRepository itemsRepository;
    private final StoresRepository storesRepository;

    @Transactional
    public ItemResponseModel createItem(ItemRequestModel request) {
        validatePositiveAmount(request.getQuantity(), "Amount must be greater than 0");
        validatePrice(request.getPrice());

        Stores store = storesRepository.findById(request.getStoreId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Store not found"));

        Items item = new Items();
        item.setName(request.getName());
        item.setPrice(request.getPrice());
        item.setQuantity(request.getQuantity());
        item.setActive(true);
        item.setStore(store);

        return toResponse(itemsRepository.save(item));
    }

    @Transactional
    public ItemResponseModel restockItem(String itemId, int amount) {
        validatePositiveAmount(amount, "Restock amount must be greater than 0");

        Items item = itemsRepository.findById(itemId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Item not found"));

        int currentQty = item.getQuantity() == null ? 0 : item.getQuantity();
        item.setQuantity(currentQty + amount);
        item.setActive(true);

        return toResponse(itemsRepository.save(item));
    }

    @Transactional
    public ItemResponseModel sellItem(String itemId, int amount) {
        validatePositiveAmount(amount, "Sell amount must be greater than 0");

        Items item = itemsRepository.findById(itemId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Item not found"));

        int currentQty = item.getQuantity() == null ? 0 : item.getQuantity();
        if (currentQty < amount) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Not enough stock available");
        }

        item.setQuantity(currentQty - amount);
        return toResponse(itemsRepository.save(item));
    }

    public List<ItemResponseModel> getStoreItems(String storeId) {
        Stores store = storesRepository.findById(storeId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Store not found"));

        return itemsRepository.findByStoreAndActiveTrue(store)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private void validatePositiveAmount(Integer amount, String message) {
        if (amount == null || amount <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
        }
    }

    private void validatePrice(BigDecimal price) {
        if (price == null || price.compareTo(BigDecimal.ZERO) < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Price cannot be negative");
        }
    }

    private ItemResponseModel toResponse(Items item) {
        return new ItemResponseModel(
                item.getItemId(),
                item.getName(),
                item.getPrice(),
                item.getQuantity(),
                item.getActive(),
                item.getStore() != null ? item.getStore().getStoreId() : null,
                item.getCreatedAt()
        );
    }
}
