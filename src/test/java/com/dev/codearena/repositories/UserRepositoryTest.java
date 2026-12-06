package com.dev.codearena.repositories;

import com.dev.codearena.models.User;
import com.dev.codearena.models.enums.UserRole;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)

class UserRepositoryTest {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EntityManager entityManager;

    // Arrange -> Act -> Assert
    @Test
    void shouldFindUserByUsername () {
        User user = User.builder()
                .name("Test User")
                .username("testuser")
                .email("test@example.com")
                .passwordHash("dummy_hash")
                .role(UserRole.USER)
                .build();

        entityManager.clear();

        userRepository.saveAndFlush(user);

        Optional<User> result = userRepository.findByUsername("testuser");

        assertThat(result).isPresent();
        assertThat(result.get()).isNotSameAs(user);
        assertThat(result.get().getUsername()).isEqualTo("testuser");
        assertThat(result.get().getEmail()).isEqualTo("test@example.com");
    }
}