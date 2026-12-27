package com.store.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.store.entities.OtpChallenge;
import com.store.entities.enums.OtpPurpose;

public interface OtpChallengeRepository extends JpaRepository<OtpChallenge, String> {

    Optional<OtpChallenge> findByEmailAndPurpose(String email, OtpPurpose purpose);

}