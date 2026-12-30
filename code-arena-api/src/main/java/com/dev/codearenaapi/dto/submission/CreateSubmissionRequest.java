package com.dev.codearenaapi.dto.submission;

import com.dev.codearenacommon.models.enums.Language;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateSubmissionRequest(
        @NotBlank
        @Size(max = 65_536, message = "Source code must not exceed 65536 characters")
        String code,
        @NotNull
        Language language
) {}
