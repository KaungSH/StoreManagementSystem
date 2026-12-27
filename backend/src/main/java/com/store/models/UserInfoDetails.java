package com.store.models;

import java.util.Collection;
import java.util.List;

import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.store.entities.Users;

public class UserInfoDetails implements UserDetails {
	
	private static final long serialVersionUID = 1L;
	
	private Users user;
	
	public UserInfoDetails(Users user) {
		this.user = user;
	}

	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {

        if (Boolean.TRUE.equals(user.getIsFired())) {
            return List.of(new SimpleGrantedAuthority("ROLE_FIRED"));
        }

	    if (!Boolean.TRUE.equals(user.getIsActive())) {
	        return List.of(new SimpleGrantedAuthority("ROLE_PENDING"));
	    }

	    return List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()));
	}

	@Override
	public @Nullable String getPassword() {
		return user.getPassword();
	}

	@Override
	public String getUsername() {
		return user.getEmail();
	}
	
	@Override
	public boolean isAccountNonExpired() {
	    return true;
	}

	@Override
	public boolean isAccountNonLocked() {
	    return true;
	}

	@Override
	public boolean isCredentialsNonExpired() {
	    return true;
	}

	@Override
	public boolean isEnabled() {
	    return Boolean.TRUE.equals(user.getEmailVerified());
	}

}
