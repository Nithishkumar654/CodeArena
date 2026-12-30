package com.dev.codearenaworker.judging.piston;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public record PistonExecuteRequest(
        String language,
        String version,
        List<SourceFile> files,
        String stdin,
        @JsonProperty("run_timeout") Integer runTimeoutMs,
        @JsonProperty("run_memory_limit") Long runMemoryLimitBytes
) {
    public record SourceFile(String name, String content) {}
}
