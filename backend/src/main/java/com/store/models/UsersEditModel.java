package com.store.models;

import java.math.BigDecimal;

import org.springframework.web.multipart.MultipartFile;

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
public class UsersEditModel {
	private String userId;
    private String fullname;

    private String profileImgPath;
    private BigDecimal salary;
    private Role role;
    private Boolean isActive;
    private MultipartFile profileImage;
}
