package com.dev.codearena.judging.piston;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class PistonExecuteResponseTest {

    @Test
    void mapsSuccessfulRunFromPistonJson() {
        String json = """
                {
                  "run": {
                    "code": 0,
                    "stdout": "5\\n",
                    "stderr": "",
                    "signal": null
                  }
                }
                """;

        JsonMapper mapper = JsonMapper.builder()
                                      .build();
        PistonExecuteResponse response =
                mapper.readValue(json,
                        PistonExecuteResponse.class);

        assertEquals(0,
                response.run()
                        .code());
        assertEquals("5\n",
                response.run()
                        .stdout());
        assertEquals("",
                response.run()
                        .stderr());
        assertNull(response.run()
                           .signal());
    }
}