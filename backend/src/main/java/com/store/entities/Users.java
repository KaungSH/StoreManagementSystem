package com.store.entities;

import java.math.BigDecimal;
import java.util.UUID;

import com.store.entities.enums.Role;

import jakarta.persistence.Column;
import org.hibernate.annotations.ColumnDefault;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "users")
@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class Users {

  @Id
  @Column(name = "user_id", length = 50)
  private String userId;

  @PrePersist
  public void generateId() {
    if (this.userId == null) {
      this.userId = UUID.randomUUID().toString();
    }
  }

  @Column(name = "fullname", nullable = false, length = 50)
  private String fullName;

  @Column(name = "email", nullable = false, unique = true, length = 255, updatable = false)
  private String email;

  @Column(name = "password", nullable = false, length = 125)
  private String password;

  @Column(name = "profile_img_path")
  private String profileImgPath;

  @ColumnDefault("0.00")
  @Column(name = "salary", nullable = false)
  private BigDecimal salary;

  @Enumerated(EnumType.STRING)
  @Column(name = "role", nullable = false)
  private Role role;

}
