package com.dev.codearenaapi.dto.submission;

import com.dev.codearenacommon.models.enums.Language;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateSubmissionRequest(
        @NotBlank
        String code,
        @NotNull
        Language language
) {}
