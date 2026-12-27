package com.store.entities;

import java.math.BigDecimal;
import java.util.UUID;

import com.store.entities.enums.Role;

import jakarta.persistence.Column;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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

  @Column(name = "fullname", nullable = false, length = 50)
  private String fullname;

  @Column(name = "email", nullable = false, unique = true, length = 255, updatable = false)
  private String email;

  @ToString.Exclude
  @Column(name = "password", nullable = false, length = 125)
  private String password;

  @Column(name = "profile_img_path")
  private String profileImgPath;

  @Column(name = "salary")
  private BigDecimal salary;

  @Enumerated(EnumType.STRING)
  @Column(name = "role")
  private Role role;
  
  @Column(name = "is_active")
  private Boolean isActive;

  @Column(name = "is_fired", nullable = false)
  private Boolean isFired = false;
  
  @ToString.Exclude
  @ManyToOne
  @JoinColumn(name = "activated_by", referencedColumnName = "user_id")
  private Users activatedBy;
  
  @Column(name = "email_verified", nullable = false)
  private Boolean emailVerified;
  
  @PrePersist
  public void initializeDefaults() {
	  if (this.userId == null) {
	      this.userId = UUID.randomUUID().toString();
	   }

      if (this.role == null) {
          this.role = Role.STAFF;
      }

      if (this.isFired == null) this.isFired = false;

      if (this.isActive == null) {
          this.isActive = false;
      }
      
      if (this.salary == null) {
          this.salary = BigDecimal.ZERO;
      }
      
      if (this.emailVerified == null) {
          this.emailVerified = true;
      }
  }

}
