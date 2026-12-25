package com.dev.codearenacommon.language;

public record LanguageSpec(
        String runtimeLanguage,
        String runtimeVersion,
        String fileName,
        boolean compiled
) {
}
