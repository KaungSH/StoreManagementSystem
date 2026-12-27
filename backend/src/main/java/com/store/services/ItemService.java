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
        validate(request);
        Stores store = storesRepository.findById(request.getStoreId())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Store not found"));
        Items item = new Items();
        item.setName(request.getName().trim());
        item.setPrice(request.getPrice());
        item.setQuantity(request.getQuantity());
        item.setActive(true);
        item.setStore(store);
        return toResponse(itemsRepository.save(item));
    }

    @Transactional
    public ItemResponseModel updateItem(String id, ItemRequestModel request) {
        validate(request);
        Items item = itemsRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Item not found"));
        Stores store = storesRepository.findById(request.getStoreId())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Store not found"));
        item.setName(request.getName().trim());
        item.setPrice(request.getPrice());
        item.setStore(store);
        return toResponse(itemsRepository.save(item));
    }

    @Transactional
    public ItemResponseModel restockItem(String id, int amount) {
        validateAmount(amount);
        Items item = findItem(id);
        item.setQuantity(item.getQuantity() + amount);
        item.setActive(true);
        return toResponse(itemsRepository.save(item));
    }

    @Transactional
    public ItemResponseModel sellItem(String id, int amount) {
        validateAmount(amount);
        Items item = findItem(id);
        if (item.getQuantity() < amount)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Not enough stock available");
        item.setQuantity(item.getQuantity() - amount);
        return toResponse(itemsRepository.save(item));
    }

    @Transactional(readOnly = true)
    public List<ItemResponseModel> getStoreItems(String storeId) {
        Stores store = storesRepository.findById(storeId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Store not found"));
        return itemsRepository.findByStore(store).stream().map(this::toResponse).toList();
    }

    @Transactional
    public void deleteItem(String id) {
        Items item = findItem(id);
        item.setActive(false);
        itemsRepository.save(item);
    }

    private Items findItem(String id) {
        return itemsRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Item not found"));
    }
    private void validate(ItemRequestModel r) {
        if (r.getName() == null || r.getName().isBlank() || r.getName().length() > 100)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Item name is required (max 100 characters)");
        if (r.getPrice() == null || r.getPrice().compareTo(BigDecimal.ZERO) < 0)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Price cannot be negative");
        if (r.getQuantity() == null || r.getQuantity() < 0)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Quantity cannot be negative");
        if (r.getStoreId() == null || r.getStoreId().isBlank())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Store is required");
    }
    private void validateAmount(int amount) {
        if (amount <= 0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Amount must be greater than 0");
    }
    private ItemResponseModel toResponse(Items i) {
        return new ItemResponseModel(i.getItemId(), i.getName(), i.getPrice(), i.getQuantity(),
            i.getActive(), i.getStore().getStoreId(), i.getCreatedAt());
    }
}
