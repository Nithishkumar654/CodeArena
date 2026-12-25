package com.dev.codearenaapi.repositories;

import com.dev.codearenaapi.config.RepositoryConfig;
import com.dev.codearenacommon.models.User;
import com.dev.codearenacommon.models.enums.UserRole;
import com.dev.codearenacommon.repositories.UserRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(RepositoryConfig.class)
class UserRepositoryTest {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EntityManager entityManager;

    // Arrange -> Act -> Assert
    @Test
    void shouldFindUserByUsername () {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        String username = "testuser_" + suffix;
        User user = User.builder()
                .name("Test User")
                .username(username)
                .email(username + "@example.com")
                .passwordHash("dummy_hash")
                .role(UserRole.USER)
                .build();

        entityManager.clear();

        userRepository.saveAndFlush(user);

        entityManager.clear();

        Optional<User> result = userRepository.findByUsername(username);

        assertThat(result).isPresent();
        assertThat(result.get()).isNotSameAs(user);
        assertThat(result.get().getUsername()).isEqualTo(username);
        assertThat(result.get().getEmail()).isEqualTo(username + "@example.com");
    }
}