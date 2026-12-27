package com.store.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import com.store.entities.Users;
import com.store.entities.enums.Role;
import com.store.repositories.UsersRepository;
import lombok.RequiredArgsConstructor;

/** Creates the first OWNER when OWNER_EMAIL and OWNER_PASSWORD are set. */
@Component
@RequiredArgsConstructor
public class OwnerSeeder implements CommandLineRunner {
    private final UsersRepository repository;
    private final PasswordEncoder encoder;
    @Value("${OWNER_EMAIL:}") private String email;
    @Value("${OWNER_PASSWORD:}") private String password;

    @Override
    public void run(String... args) {
        if (email.isBlank() || password.isBlank() || repository.existsByEmail(email)) return;
        Users u = new Users();
        u.setFullname("Store Owner");
        u.setEmail(email);
        u.setPassword(encoder.encode(password));
        u.setRole(Role.OWNER);
        u.setIsActive(true);
        repository.save(u);
    }
}
