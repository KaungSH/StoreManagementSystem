package com.store.common;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class SecretConfigTest implements CommandLineRunner {

    @Value("${jwt.secret}")
    private String secret;

    @Override
    public void run(String... args) {
        System.out.println("JWT Secret loaded: " + (secret != null));
        System.out.println("Secret length: " + secret.length());
    }
}
