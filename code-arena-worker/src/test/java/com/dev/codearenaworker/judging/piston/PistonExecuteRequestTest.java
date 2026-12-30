package com.dev.codearenaworker.judging.piston;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PistonExecuteRequestTest {

    @Test
    void serializesPythonRequestWithOneFileAndStdin() {
        var file = new PistonExecuteRequest.SourceFile("main.py",
                "print(input())");
        var request = new PistonExecuteRequest(
                "python",
                "3.12.0",
                List.of(file),
                "-3 8\n",
                2000,
                256L * 1024 * 1024
        );

        JsonMapper mapper = JsonMapper.builder()
                                      .build();
        String actualJson = mapper.writeValueAsString(request);

        String expectedJson = """
                {
                  "language": "python",
                  "version": "3.12.0",
                  "files": [
                    {"name": "main.py", "content": "print(input())"}
                  ],
                  "stdin": "-3 8\\n",
                  "run_timeout": 2000,
                  "run_memory_limit": 268435456
                }
                """;

        assertEquals(mapper.readTree(expectedJson),
                mapper.readTree(actualJson));
    }
}