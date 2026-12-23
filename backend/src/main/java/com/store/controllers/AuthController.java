package com.store.controllers;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestBody;

import com.store.entities.AuthRequest;
import com.store.mappers.UserMapper;
import com.store.models.UsersModel;
import com.store.services.JwtService;
import com.store.services.UsersInfoService;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/auth")
public class AuthController {
	
	private final UsersInfoService service;
	private final JwtService jwtService;
	private final AuthenticationManager authManager;
	
	@GetMapping("/welcome")
	public String welcome() {
		return "Welcome this controller is no secure";//lol
	}
	
	@PostMapping("/register")
	public String register(@RequestBody UsersModel model) {
		return service.addUser(UserMapper.toEntity(model));
	}
	
	@PostMapping("/generateToken")
	public String generateToken(@RequestBody AuthRequest authRequest) {
		Authentication authentication = authManager.authenticate(
				new UsernamePasswordAuthenticationToken(authRequest.getEmail(), authRequest.getPassword()));
		if (authentication.isAuthenticated()) {
			String role = service.loadUserByUsername(authRequest.getEmail())
					.getAuthorities()
					.iterator()
					.next()
					.getAuthority()
					.replace("ROLE_", "");
			return jwtService.generateToken(authRequest.getEmail(), role);
		} else {
			throw new UsernameNotFoundException("Invalid User Request!");
		}
	}

}
