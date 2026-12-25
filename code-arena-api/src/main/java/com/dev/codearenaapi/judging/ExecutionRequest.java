package com.dev.codearenaapi.judging;

public record ExecutionRequest(
        String runtimeLanguage,
        String runtimeVersion,
        String fileName,
        String sourceCode,
        String stdin,
        Integer runTimeoutMs
) {}
