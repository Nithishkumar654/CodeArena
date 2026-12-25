package com.dev.codearenaapi.config;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;

class PasswordEncoderTest {
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder(12);

    @Test
    void shouldEncodeAndVerifyPassword() {
        String password = "password123@";
        String hash1 = passwordEncoder.encode(password);
        String hash2 =  passwordEncoder.encode(password);

        System.out.println(hash1);
        System.out.println(hash2);

        assertThat(hash1).isNotEqualTo(hash2);
        assertThat(passwordEncoder.matches(password, hash1)).isTrue();
        assertThat(passwordEncoder.matches(password, hash2)).isTrue();
        assertThat(passwordEncoder.matches("wrongPass", hash1)).isFalse();
    }

    @Test
    void benchmarkPasswordEncoding() {
        String password = "password123@";

        for (int strength = 10; strength < 15; strength++) {
            PasswordEncoder passwordEncoder = new BCryptPasswordEncoder(strength);
            long start = System.nanoTime();
            passwordEncoder.encode(password);
            long end = System.nanoTime();
            double duration = (end - start) / 1_000_000.0;
            System.out.printf("Strength: %d, Time: %.2f ms%n", strength, duration);
        }
    }
}
