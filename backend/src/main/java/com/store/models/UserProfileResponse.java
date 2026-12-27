package com.store.models;

public record UserProfileResponse(
    String userId,
    String fullname,
    String email,
    String profileImgPath
) {}