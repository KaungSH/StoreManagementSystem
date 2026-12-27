package com.store.repositories;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.store.entities.Users;
import com.store.entities.enums.Role;

import jakarta.transaction.Transactional;

public interface UsersRepository extends JpaRepository<Users, String> {

    Optional<Users> findByEmail(String email);

    boolean existsByEmail(String email);

    List<Users> findByIsActiveFalse();

    List<Users> findByIsActiveFalseAndIsFiredFalseAndEmailVerifiedTrue();

    List<Users> findByRoleInAndIsActiveTrueAndIsFiredFalse(List<Role> roles);
    
    List<Users> findByIsActiveFalseAndEmailVerifiedTrue();
    
    List<Users> findByRole(Role role);
    
    @Modifying
    @Transactional
    @Query("update Users u set u.fullname = :fullname, u.profileImgPath = :profileImgPath where u.userId = :userId")
    public int selfUpdate(@Param("fullname") String fullname, @Param("profileImgPath") String profileImgPath, @Param("userId") String userId);
    
    @Modifying
    @Transactional
    @Query("update Users u set u.role = :role where u.userId = :userId")
    public int changeRole(@Param("role") Role role, @Param("userId") String userId);
    
    @Modifying
    @Transactional
    @Query("update Users u set u.salary = :salary where u.userId = :userId")
    public int changePay(@Param("salary") BigDecimal salary, @Param("userId") String userId);
    
    @Modifying
    @Transactional
    @Query("update Users u set u.isActive = :isActive where u.userId = :userId")
    public int changeActive(@Param("isActive") Boolean isActive, @Param("userId") String userId);
}
