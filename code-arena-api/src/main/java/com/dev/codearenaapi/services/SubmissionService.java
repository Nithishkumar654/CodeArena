package com.dev.codearenaapi.services;

import com.dev.codearenaapi.dto.submission.SubmissionSummarySlice;
import com.dev.codearenaapi.models.Submission;
import com.dev.codearenaapi.models.enums.Language;


public interface SubmissionService {
    Submission createSubmission(String username, String slug, String sourceCode, Language language);
    SubmissionSummarySlice getUserSubmissionSummaries(String username, Long cursorId, Integer size);
    boolean existsById(Long id);
    Submission getSubmissionById(Long id);
}
