package com.dev.codearenaapi.dto.submission;

import java.util.List;

public record SubmissionResponseSlice(
        List<SubmissionResponse> content,
        Long nextCursor,
        boolean hasNext
) {
}
