package com.dev.codearena.services;

import com.dev.codearena.dto.submission.SubmissionResponseSlice;
import com.dev.codearena.dto.submission.SubmissionSummarySlice;
import com.dev.codearena.models.Submission;
import com.dev.codearena.models.enums.Language;


public interface SubmissionService {
    Submission createSubmission(String username, String slug, String sourceCode, Language language);
    SubmissionSummarySlice getUserSubmissionSummaries(String username, Long cursorId, Integer size);
    boolean existsById(Long id);
    Submission getSubmissionById(Long id);
}
