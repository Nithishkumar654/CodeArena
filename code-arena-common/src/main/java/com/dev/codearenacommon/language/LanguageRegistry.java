package com.dev.codearenacommon.language;

import com.dev.codearenacommon.exceptions.InvalidRequestException;
import com.dev.codearenacommon.models.enums.Language;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.Map;

@Component
public class LanguageRegistry {
    private final Map<Language, LanguageSpec> specs;

    public LanguageRegistry() {
        EnumMap<Language, LanguageSpec> map = new EnumMap<>(Language.class);
        map.put(Language.PYTHON, new LanguageSpec("python", "3.12.0", "main.py", false));
        map.put(Language.C, new LanguageSpec("c", "10.2.0", "main.c", true));
        map.put(Language.CPP, new LanguageSpec("c++", "10.2.0", "main.cpp", true));
        map.put(Language.JAVA, new LanguageSpec("java", "15.0.2", "Main.java", true));
        this.specs = Map.copyOf(map);
    }

    public LanguageSpec getRequired(Language language) {
        LanguageSpec spec = specs.get(language);
        if (spec == null)
            throw new InvalidRequestException("Language " + language + " is not currently supported");
        return spec;
    }
}
