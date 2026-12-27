package com.store.controllers;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.Map;
import java.util.List;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.store.entities.AuthRequest;
import com.store.entities.enums.Role;
import com.store.models.EmailRequest;
import com.store.models.OtpVerificationRequest;
import com.store.models.PasswordResetConfirmRequest;
import com.store.models.RegisterModel;
import com.store.models.ResetTokenResponse;
import com.store.models.UsersModel;
import com.store.services.JwtService;
import com.store.services.UsersInfoService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/auth")
public class AuthController {

	private static final long COOKIE_EXPIRATION = 7 * 24 * 60 * 60;

	private final UsersInfoService service;
	private final JwtService jwtService;
	private final AuthenticationManager authManager;

	@GetMapping("/welcome")
	public String welcome() {
		return "Welcome this controller is no secure";
	}

	@GetMapping("/protected")
	public String protecteD() {
		return "Welcome this controller method is protected";
	}

	@PostMapping(value = "/register", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<String> register(@Valid @ModelAttribute RegisterModel model) throws IOException {
		service.registerUser(model);

		return ResponseEntity.status(HttpStatus.CREATED)
				.body("Registration successful. Please check your email for your verification OTP.");
	}

	@PostMapping("/login")
	public ResponseEntity<String> login(@RequestBody AuthRequest authRequest) {

		Authentication authentication = authManager.authenticate(
				new UsernamePasswordAuthenticationToken(authRequest.getEmail(), authRequest.getPassword()));

		if (!authentication.isAuthenticated()) {
			throw new UsernameNotFoundException("Invalid User Request!");
		}

		String token = jwtService.generateToken(authRequest.getEmail());
		
		System.out.println("token : " + token);

		ResponseCookie cookie = ResponseCookie.from("accessToken", token).httpOnly(true).secure(false) // Change to true
																										// when using
																										// HTTPS
				.path("/").maxAge(COOKIE_EXPIRATION).sameSite("Lax").build();

		return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, cookie.toString()).body("Login successful");
	}

	@PostMapping("/logout")
	public ResponseEntity<String> logout() {

		ResponseCookie cookie = ResponseCookie.from("accessToken", "").httpOnly(true).secure(false).path("/").maxAge(0)
				.sameSite("Lax").build();

		return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, cookie.toString()).body("Logout successful");
	}

	@GetMapping("/me")
	public ResponseEntity<?> currentUser(Authentication authentication) {

		if (authentication == null || !authentication.isAuthenticated()) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}

		boolean isFired = authentication.getAuthorities().stream().anyMatch(authority -> authority.getAuthority().equals("ROLE_FIRED"));
		boolean isActive = !isFired && authentication.getAuthorities().stream()
				.anyMatch(authority -> authority.getAuthority().startsWith("ROLE_")
						&& !authority.getAuthority().equals("ROLE_PENDING"));

		String role = authentication.getAuthorities().stream().map(authority -> authority.getAuthority())
				.filter(authority -> authority.startsWith("ROLE_")).map(authority -> authority.substring(5)).findFirst()
				.orElse(null);

		UsersModel current = service.getCurrentUser(authentication.getName());
        return ResponseEntity.ok(Map.of(
                "userId", current.getUserId(),
                "email", authentication.getName(),
                "fullname", current.getFullname() == null ? "" : current.getFullname(),
                "profileImgPath", current.getProfileImgPath() == null ? "" : current.getProfileImgPath(),
                "role", role,
                "isActive", isActive,
                "isFired", isFired));
	}

	@PatchMapping("/{userId}/activate")
	@PreAuthorize("hasAnyRole('OWNER', 'MANAGER')")
	public ResponseEntity<String> activateUser(@PathVariable String userId, @RequestBody UsersModel model,
			Authentication authentication) {

		boolean isOwner = authentication.getAuthorities().stream()
				.anyMatch(authority -> authority.getAuthority().equals("ROLE_OWNER"));

		// Salary is required and cannot be negative.
		if (model.getSalary() == null || model.getSalary().compareTo(BigDecimal.ZERO) < 0) {
			return ResponseEntity.badRequest().body("Please provide a valid salary.");
		}

		Role requestedRole = model.getRole();

		// Only STAFF and MANAGER are valid activation roles.
		if (requestedRole != null && requestedRole != Role.STAFF && requestedRole != Role.MANAGER) {
			return ResponseEntity.badRequest().body("Invalid role selection.");
		}

		// Managers cannot promote staff to MANAGER.
		if (!isOwner && requestedRole == Role.MANAGER) {

			return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Managers cannot promote staff members.");
		}

		Role assignedRole = isOwner && requestedRole == Role.MANAGER ? Role.MANAGER : Role.STAFF;
		service.activateUser(userId, assignedRole, model.getSalary(), authentication.getName());

		return ResponseEntity.ok("User activated successfully.");
	}

	@PostMapping("/verify-email")
	public ResponseEntity<String> verifyEmail(@Valid @RequestBody OtpVerificationRequest request) {

		service.verifyRegistrationOtp(request.email(), request.otp());

		return ResponseEntity.ok("Email verified successfully. Please wait for account activation.");
	}

	@PostMapping("/resend-registration-otp")
	public ResponseEntity<String> resendRegistrationOtp(@Valid @RequestBody EmailRequest request) {

		service.resendRegistrationOtp(request.email());

		return ResponseEntity.ok("If your account requires verification, an OTP will be sent.");
	}

	@PostMapping("/password-reset/request")
	public ResponseEntity<String> requestPasswordReset(@Valid @RequestBody EmailRequest request) {

		service.requestPasswordReset(request.email());

		return ResponseEntity.ok("If a verified account exists for this email, a password reset OTP will be sent.");
	}

	@PostMapping("/password-reset/verify")
	public ResponseEntity<ResetTokenResponse> verifyPasswordResetOtp(
			@Valid @RequestBody OtpVerificationRequest request) {

		String resetToken = service.verifyPasswordResetOtp(request.email(), request.otp());

		return ResponseEntity.ok(new ResetTokenResponse(resetToken));
	}

	@PostMapping("/password-reset/confirm")
	public ResponseEntity<String> confirmPasswordReset(@Valid @RequestBody PasswordResetConfirmRequest request) {

		service.resetPassword(request.email(), request.resetToken(), request.newPassword());

		return ResponseEntity.ok("Password changed successfully. You can now log in with your new password.");
	}

	@GetMapping("/pending")
	@PreAuthorize("hasAnyRole('OWNER', 'MANAGER')")
	public List<UsersModel> getPendingUsers() {
		return service.getPendingUsers();
	}
}