package com.dev.codearena.judging.piston;

public record PistonExecuteResponse(Run run) {
    public record Run(Integer code, String stdout, String stderr, String signal) {
    }
}