package com.dev.codearenaworker.judging.piston;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class PistonExecuteResponseTest {

    @Test
    void mapsTimeoutMetricsAndCompileStageFromPistonJson() {
        String json = """
                    {
                      "compile": {
                        "code": 0,
                        "stdout": "",
                        "stderr": ""
                      },
                      "run": {
                        "code": null,
                        "stdout": "",
                        "stderr": "",
                        "signal": "SIGKILL",
                        "status": "TO",
                        "message": "Time limit exceeded (wall clock)",
                        "wall_time": 421,
                        "cpu_time": 406,
                        "memory": 4020000
                      }
                    }
                    """;

        JsonMapper mapper = JsonMapper.builder().build();
        PistonExecuteResponse response = mapper.readValue(json, PistonExecuteResponse.class);

        assertEquals(0, response.compile().code());
        assertEquals("TO", response.run().status());
        assertEquals(421L, response.run().wallTimeMs());
        assertEquals(406L, response.run().cpuTimeMs());
        assertEquals(4020000L, response.run().memoryBytes());
    }
}