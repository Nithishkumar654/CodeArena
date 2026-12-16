package com.dev.codearena.dto.submission;

import com.dev.codearena.dto.SubmissionSummary;

import java.util.List;

public record SubmissionSummarySlice(
        List<SubmissionSummary> content,
        Long nextCursor,
        boolean hasNext
) {
}
