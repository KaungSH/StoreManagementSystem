package com.store.repositories;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.store.entities.Stores;
import com.store.entities.Users;

public interface StoresRepository extends JpaRepository<Stores, String> {
    Optional<Stores> findByLocation(String location);
    Optional<Stores> findByManager(Users manager);
    Optional<Stores> findByName(String name);
    List<Stores> findAllByOrderByNameAsc();
    boolean existsByNameAndStoreIdNot(String name, String storeId);
    boolean existsByLocationAndStoreIdNot(String location, String storeId);
}
