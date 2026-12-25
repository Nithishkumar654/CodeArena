package com.dev.codearenaworker.judging.piston;

import com.fasterxml.jackson.annotation.JsonProperty;

public record PistonExecuteResponse(Stage compile, Stage run) {
    public record Stage(
            Integer code,
            String stdout,
            String stderr,
            String signal,
            String status,
            String message,
            @JsonProperty("wall_time") Long wallTimeMs,
            @JsonProperty("cpu_time") Long cpuTimeMs,
            @JsonProperty("memory") Long memoryBytes
    ) {}
}