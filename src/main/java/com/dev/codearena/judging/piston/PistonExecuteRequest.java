package com.dev.codearena.judging.piston;

import java.util.List;

public record PistonExecuteRequest(
        String language,
        String version,
        List<SourceFile> files,
        String stdin
) {
    public record SourceFile(String name, String content) {}
}
