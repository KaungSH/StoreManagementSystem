package com.store.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.store.entities.Stores;
import com.store.entities.Users;

public interface StoresRepository extends JpaRepository<Stores, String>{
    
    public Optional<Stores> findByLocation(String location);
    public Optional<Stores> findByManager(Users manager);
    public Optional<Stores> findByName(String name);
    
}
