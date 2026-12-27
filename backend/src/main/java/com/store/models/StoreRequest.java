package com.store.models;

import java.math.BigDecimal;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class StoreRequest {
    @NotBlank private String name;
    @NotBlank private String location;
    @NotNull @DecimalMin(value = "0.00") private BigDecimal budget;
    // Null or blank means no manager is assigned.
    private String managerId;
}
