package com.store.services;

import java.math.BigDecimal;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.store.entities.Users;
import com.store.entities.enums.Role;
import com.store.models.UserInfoDetails;
import com.store.repositories.UsersRepository;

@Service
public class UsersInfoService implements UserDetailsService {
	
	private final UsersRepository repository;
	private final PasswordEncoder encoder;
	
	public UsersInfoService(
            UsersRepository repository,
            PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.encoder = passwordEncoder;
    }
	
	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		Users user = repository.findByEmail(username).orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + username));
		return new UserInfoDetails(user);
	}
	
	public String addUser(Users user) {
		user.setPassword(encoder.encode(user.getPassword()));
		if (user.getRole() == null) {
			user.setRole(Role.OWNER);
		}
		if (user.getSalary() == null) {
			user.setSalary(BigDecimal.ZERO);
		}
		repository.save(user);
		return "User added successfully";
	}

	
}