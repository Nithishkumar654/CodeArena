package com.dev.codearena.dto.submission;

import com.dev.codearena.models.enums.Language;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CreateSubmissionRequest(
        @NotBlank
        String code,
        @NotNull
        Language language
) {}
