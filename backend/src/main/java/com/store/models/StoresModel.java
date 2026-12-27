package com.store.models;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@AllArgsConstructor
@NoArgsConstructor
@Getter @Setter @ToString
public class StoresModel {
  
    private String storeId;
    private String name;
    private String location;
    private BigDecimal budget;
    private String managerId;

}
