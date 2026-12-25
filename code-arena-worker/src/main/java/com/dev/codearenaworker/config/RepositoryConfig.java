package com.dev.codearenaworker.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@Configuration
@EnableJpaRepositories(basePackages = "com.dev.codearenacommon.repositories")
public class RepositoryConfig {
}
