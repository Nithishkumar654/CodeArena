package com.dev.codearenaworker.judging;

public record ExecutionResult(
        StageResult compile,
        StageResult run
) {
    public record StageResult(
            Integer code,
            String stdout,
            String stderr,
            String signal,
            String status,
            String message,
            Long wallTimeMs,
            Long cpuTimeMs,
            Long memoryBytes
    ) {}
}
