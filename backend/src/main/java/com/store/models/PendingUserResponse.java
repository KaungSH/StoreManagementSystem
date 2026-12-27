package com.store.models;

import java.math.BigDecimal;

import com.store.entities.enums.Role;

public record PendingUserResponse(
        String userId,
        String fullname,
        String email,
        String profileImgPath,
        BigDecimal salary,
        Role role,
        Boolean isActive,
        String activatedBy
) {
}
