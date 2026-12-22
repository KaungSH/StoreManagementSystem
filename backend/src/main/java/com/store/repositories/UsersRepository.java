package com.store.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.store.entities.Users;
import java.util.Optional;

public interface UsersRepository extends JpaRepository<Users, String>{
    
    public Optional<Users> findByEmail(String email);
}
