package com.store.models;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ItemResponseModel {

    private String itemId;
    private String name;
    private BigDecimal price;
    private Integer quantity;
    private Boolean active;
    private String storeId;
    private LocalDateTime createdAt;
}
