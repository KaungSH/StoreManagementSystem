package com.store.services;

import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.math.BigDecimal;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.store.entities.Users;
import com.store.entities.enums.OtpPurpose;
import com.store.entities.enums.Role;
import com.store.mappers.UserMapper;
import com.store.models.RegisterModel;
import com.store.models.UserInfoDetails;
import com.store.models.UsersModel;
import com.store.repositories.UsersRepository;
import com.store.utils.FileSaveUtil;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UsersInfoService implements UserDetailsService {

	private final UsersRepository repository;
	private final PasswordEncoder encoder;
	private final FileSaveUtil fileSaveUtil;
	private final OtpService otpService;

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		Users user = repository.findByEmail(username)
				.orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + username));
		return new UserInfoDetails(user);
	}

	public String addUser(Users user) {

		user.setPassword(encoder.encode(user.getPassword()));

		repository.save(user);

		return "User registered successfully!";
	}

	public void activateUser(String userId, Role role, BigDecimal salary, String activatedByEmail) {

		Users user = repository.findById(userId).orElseThrow(() -> new UsernameNotFoundException("User not found."));

		Users activator = repository.findByEmail(activatedByEmail)
				.orElseThrow(() -> new UsernameNotFoundException("Activator not found."));
		
		if (!Boolean.TRUE.equals(user.getEmailVerified())) {
		    throw new IllegalArgumentException("Employee must verify their email before activation.");
		}

		user.setRole(role);
		user.setSalary(salary);
		user.setIsActive(true);
		user.setActivatedBy(activator);

		repository.save(user);
	}

	public void registerUser(RegisterModel model) throws IOException {

		String email = model.getEmail().trim().toLowerCase(Locale.ROOT);

		if (repository.existsByEmail(email)) {

			throw new IllegalArgumentException("Email is already registered.");
		}

		Users user = new Users();

		user.setFullname(model.getFullName());
		user.setEmail(email);

		user.setPassword(encoder.encode(model.getPassword()));

		user.setEmailVerified(false);

		String profileImagePath = fileSaveUtil.saveProfileImage(model.getProfileImage());

		user.setProfileImgPath(profileImagePath);

		// isActive remains false through your existing entity default.
		repository.save(user);

		// Send registration OTP after saving the account.
		otpService.requestOtp(email, OtpPurpose.REGISTRATION);
	}

	public void verifyRegistrationOtp(String email, String otp) {

		String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);

		Users user = repository.findByEmail(normalizedEmail)
				.orElseThrow(() -> new IllegalArgumentException("Invalid or expired verification request."));

		if (Boolean.TRUE.equals(user.getEmailVerified())) {
			return;
		}

		otpService.verifyOtp(normalizedEmail, otp, OtpPurpose.REGISTRATION);

		user.setEmailVerified(true);

		repository.save(user);
	}

	public void resendRegistrationOtp(String email) {

		String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);

		Users user = repository.findByEmail(normalizedEmail).orElse(null);

		if (user == null || Boolean.TRUE.equals(user.getEmailVerified())) {

			return;
		}

		otpService.requestOtp(normalizedEmail, OtpPurpose.REGISTRATION);
	}

	public void requestPasswordReset(String email) {

		String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);

		Users user = repository.findByEmail(normalizedEmail).orElse(null);

		if (user == null || !Boolean.TRUE.equals(user.getEmailVerified())) {

			return;
		}

		otpService.requestOtp(normalizedEmail, OtpPurpose.PASSWORD_RESET);
	}

	public String verifyPasswordResetOtp(String email, String otp) {

		String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);

		Users user = repository.findByEmail(normalizedEmail)
				.orElseThrow(() -> new IllegalArgumentException("Invalid or expired reset request."));

		if (Boolean.TRUE.equals(user.getIsFired())) throw new IllegalArgumentException("Fired accounts cannot be reactivated.");

		if (!Boolean.TRUE.equals(user.getEmailVerified())) {

			throw new IllegalArgumentException("Email address has not been verified.");
		}

		return otpService.createPasswordResetToken(normalizedEmail, otp);
	}

	public void resetPassword(String email, String resetToken, String newPassword) {

		String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);

		Users user = repository.findByEmail(normalizedEmail)
				.orElseThrow(() -> new IllegalArgumentException("Invalid password reset request."));

        if (Boolean.TRUE.equals(user.getIsFired())) {
            throw new IllegalArgumentException("This account is inactive.");
        }

		otpService.validateResetToken(normalizedEmail, resetToken);

		user.setPassword(encoder.encode(newPassword));

		repository.save(user);

		// The reset token cannot be reused.
		otpService.consumeResetToken(normalizedEmail);
	}

    public UsersModel getCurrentUser(String email) {
        Users user = repository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found."));
        return UserMapper.toModel(user);
    }

	public List<UsersModel> getPendingUsers() {
		return repository.findByIsActiveFalseAndIsFiredFalseAndEmailVerifiedTrue().stream().map(UserMapper::toModel).toList();
	}

}