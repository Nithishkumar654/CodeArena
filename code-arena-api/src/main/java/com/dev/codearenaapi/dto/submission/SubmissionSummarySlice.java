package com.dev.codearenaapi.dto.submission;

import com.dev.codearenacommon.dto.SubmissionSummary;

import java.util.List;

public record SubmissionSummarySlice(
        List<SubmissionSummary> content,
        Long nextCursor,
        boolean hasNext
) {
}
