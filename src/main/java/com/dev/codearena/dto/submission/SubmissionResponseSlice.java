package com.dev.codearena.dto.submission;

import java.util.List;

public record SubmissionResponseSlice(
        List<SubmissionResponse> content,
        Long nextCursor,
        boolean hasNext
) {
}
