package com.store.models;

import java.math.BigDecimal;

import com.store.entities.enums.Role;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@ToString
public class UsersModel {

    private String userId;
    private String fullname;
    private String email;

    @ToString.Exclude
    private String password;

    private String profileImgPath;
    private BigDecimal salary;
    private Role role;
    private Boolean isActive;
    private Boolean isFired;
    private String activatedBy;

}