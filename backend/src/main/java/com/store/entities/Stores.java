package com.store.entities;

import java.math.BigDecimal;
import java.util.UUID;

import jakarta.persistence.Column;
import org.hibernate.annotations.ColumnDefault;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "stores")
@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class Stores {

  @Id
  @Column(name = "store_id", length = 50)
  private String storeId;

  @PrePersist
  public void generateId() {
    if (this.storeId == null) {
      this.storeId = UUID.randomUUID().toString();
    }
  }

  @Column(name = "name", nullable = false, length = 45, unique = true)
  private String name;

  @Column(name = "location", nullable = false, length = 125, unique = true)
  private String location;

  @ColumnDefault("0.00")
  @Column(name = "budget", nullable = false, precision = 15, scale = 2)
  private BigDecimal budget;

  @ToString.Exclude
  @ManyToOne
  @JoinColumn(name = "manager", referencedColumnName = "user_id", nullable = false)
  private Users manager;
}
