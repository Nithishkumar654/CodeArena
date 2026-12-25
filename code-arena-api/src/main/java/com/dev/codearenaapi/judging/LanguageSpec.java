package com.dev.codearenaapi.judging;

public record LanguageSpec(
        String runtimeLanguage,
        String runtimeVersion,
        String fileName,
        boolean compiled
) {
}
