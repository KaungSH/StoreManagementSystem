package com.store.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.store.entities.Items;
import com.store.entities.Stores;

public interface ItemsRepository extends JpaRepository<Items, String> {

    List<Items> findByStore(Stores store);

    List<Items> findByStoreAndActiveTrue(Stores store);

    Optional<Items> findByItemIdAndStore_StoreId(String itemId, String storeId);
}
