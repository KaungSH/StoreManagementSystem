package com.store.services;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Locale;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.mail.MailException;

import com.store.entities.OtpChallenge;
import com.store.entities.enums.OtpPurpose;
import com.store.repositories.OtpChallengeRepository;

@Service
public class OtpService {

	private final OtpChallengeRepository repository;
	private final EmailService emailService;

	private final String hmacSecret;
	private final long expiration;
	private final int maxAttempts;
	private final long resendCooldown;
	private final int maxRequestsPerHour;

	private final SecureRandom secureRandom = new SecureRandom();

	public OtpService(OtpChallengeRepository repository, EmailService emailService,
			@Value("${otp.hmac-secret}") String hmacSecret, @Value("${otp.expiration}") long expiration,
			@Value("${otp.max-attempts}") int maxAttempts, @Value("${otp.resend-cooldown}") long resendCooldown,
			@Value("${otp.max-requests-per-hour}") int maxRequestsPerHour) {

		this.repository = repository;
		this.emailService = emailService;

		this.hmacSecret = hmacSecret;
		this.expiration = expiration;
		this.maxAttempts = maxAttempts;
		this.resendCooldown = resendCooldown;
		this.maxRequestsPerHour = maxRequestsPerHour;

		if (hmacSecret == null || hmacSecret.getBytes(StandardCharsets.UTF_8).length < 32) {

			throw new IllegalStateException("OTP_HMAC_SECRET must contain at least 32 bytes.");
		}
	}

	// Generate a six-digit numeric OTP.
	private String generateOtp() {

		int number = secureRandom.nextInt(1_000_000);

		return String.format("%06d", number);
	}

	// Generate a secure random reset token.
	private String generateResetToken() {

		byte[] bytes = new byte[32];

		secureRandom.nextBytes(bytes);

		return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
	}

	// HMAC-SHA256 hashing.
	private String hash(String value) {

		try {

			Mac mac = Mac.getInstance("HmacSHA256");

			SecretKeySpec key = new SecretKeySpec(hmacSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");

			mac.init(key);

			byte[] result = mac.doFinal(value.getBytes(StandardCharsets.UTF_8));

			return HexFormat.of().formatHex(result);

		} catch (GeneralSecurityException e) {

			throw new IllegalStateException("Unable to hash OTP.", e);
		}
	}

	private String normalizeEmail(String email) {

		return email.trim().toLowerCase(Locale.ROOT);
	}

	// Send a new OTP or resend an existing challenge.
	public void requestOtp(String rawEmail, OtpPurpose purpose) {

		String email = normalizeEmail(rawEmail);

		Instant now = Instant.now();

		OtpChallenge challenge = repository.findByEmailAndPurpose(email, purpose).orElseGet(() -> {

			OtpChallenge newChallenge = new OtpChallenge();

			newChallenge.setEmail(email);
			newChallenge.setPurpose(purpose);

			return newChallenge;
		});

		// Reset the hourly request counter when the window expires.
		if (challenge.getRequestWindowStartedAt() == null
				|| !now.isBefore(challenge.getRequestWindowStartedAt().plusSeconds(3600))) {

			challenge.setRequestWindowStartedAt(now);
			challenge.setRequestCount(0);
		}

		// Enforce hourly request limit.
		if (challenge.getRequestCount() >= maxRequestsPerHour) {

			throw new IllegalArgumentException("OTP request limit reached. Please try again later.");
		}

		// Enforce resend cooldown.
		if (challenge.getLastSentAt() != null && now.isBefore(challenge.getLastSentAt().plusMillis(resendCooldown))) {

			throw new IllegalArgumentException("Please wait before requesting another OTP.");
		}

		String otp = generateOtp();

		challenge.setOtpHash(hash(purpose.name() + "|" + email + "|" + otp));

		challenge.setCreatedAt(now);
		challenge.setExpiresAt(now.plusMillis(expiration));
		challenge.setLastSentAt(now);

		challenge.setAttempts(0);
		challenge.setRequestCount(challenge.getRequestCount() + 1);

		challenge.setVerifiedAt(null);
		challenge.setResetTokenHash(null);
		challenge.setResetTokenExpiresAt(null);

		repository.save(challenge);

		try {

			emailService.sendOtp(email, otp, purpose);

		} catch (MailException e) {

			// Permit retry if the email could not be delivered.
			challenge.setLastSentAt(null);
			challenge.setRequestCount(Math.max(0, challenge.getRequestCount() - 1));
			challenge.setOtpHash(null);
			challenge.setExpiresAt(null);

			repository.save(challenge);

			throw new IllegalStateException("Unable to send OTP email. Please try again.");
		}
	}

	// Verify an OTP.
	public void verifyOtp(String rawEmail, String otp, OtpPurpose purpose) {

		String email = normalizeEmail(rawEmail);

		OtpChallenge challenge = repository.findByEmailAndPurpose(email, purpose)
				.orElseThrow(() -> new IllegalArgumentException("Invalid or expired OTP."));

		Instant now = Instant.now();

		if (challenge.getVerifiedAt() != null) {

			throw new IllegalArgumentException("This OTP has already been used.");
		}

		if (challenge.getExpiresAt() == null || !now.isBefore(challenge.getExpiresAt())) {

			throw new IllegalArgumentException("OTP has expired. Please request another one.");
		}

		if (challenge.getAttempts() >= maxAttempts) {

			throw new IllegalArgumentException("Maximum OTP verification attempts exceeded.");
		}

		String expectedHash = hash(purpose.name() + "|" + email + "|" + otp);

		boolean matches = MessageDigest.isEqual(expectedHash.getBytes(StandardCharsets.UTF_8),
				challenge.getOtpHash().getBytes(StandardCharsets.UTF_8));

		if (!matches) {

			challenge.setAttempts(challenge.getAttempts() + 1);

			repository.save(challenge);

			throw new IllegalArgumentException("Incorrect OTP. Please try again.");
		}

		challenge.setVerifiedAt(now);

		repository.save(challenge);
	}

	// Verify password-reset OTP and issue a short-lived reset token.
	public String createPasswordResetToken(String email, String otp) {

		verifyOtp(email, otp, OtpPurpose.PASSWORD_RESET);

		String normalizedEmail = normalizeEmail(email);

		OtpChallenge challenge = repository.findByEmailAndPurpose(normalizedEmail, OtpPurpose.PASSWORD_RESET)
				.orElseThrow(() -> new IllegalArgumentException("Invalid reset request."));

		String resetToken = generateResetToken();

		challenge.setResetTokenHash(hash("RESET|" + normalizedEmail + "|" + resetToken));

		challenge.setResetTokenExpiresAt(Instant.now().plusMillis(expiration));

		repository.save(challenge);

		return resetToken;
	}

	// Validate the reset token before changing the password.
	public void validateResetToken(String email, String resetToken) {

		String normalizedEmail = normalizeEmail(email);

		OtpChallenge challenge = repository.findByEmailAndPurpose(normalizedEmail, OtpPurpose.PASSWORD_RESET)
				.orElseThrow(() -> new IllegalArgumentException("Invalid reset token."));

		if (challenge.getResetTokenHash() == null || challenge.getResetTokenExpiresAt() == null
				|| !Instant.now().isBefore(challenge.getResetTokenExpiresAt())) {

			throw new IllegalArgumentException("Reset token is invalid or expired.");
		}

		String expectedHash = hash("RESET|" + normalizedEmail + "|" + resetToken);

		boolean matches = MessageDigest.isEqual(expectedHash.getBytes(StandardCharsets.UTF_8),
				challenge.getResetTokenHash().getBytes(StandardCharsets.UTF_8));

		if (!matches) {

			throw new IllegalArgumentException("Invalid reset token.");
		}
	}

	// Consume the reset token after a successful password change.
	public void consumeResetToken(String email) {

		String normalizedEmail = normalizeEmail(email);

		OtpChallenge challenge = repository.findByEmailAndPurpose(normalizedEmail, OtpPurpose.PASSWORD_RESET)
				.orElseThrow();

		challenge.setOtpHash(null);
		challenge.setExpiresAt(null);
		challenge.setResetTokenHash(null);
		challenge.setResetTokenExpiresAt(null);
		challenge.setVerifiedAt(null);

		repository.save(challenge);
	}
}