package com.dev.codearenaapi;

import com.dev.codearenacommon.language.LanguageRegistry;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.Import;

@SpringBootApplication
@EntityScan("com.dev.codearenacommon.models")
@Import(LanguageRegistry.class)
public class CodeArenaApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(CodeArenaApiApplication.class, args);
    }

}
