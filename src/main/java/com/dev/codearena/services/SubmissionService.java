package com.dev.codearena.services;

import com.dev.codearena.dto.submission.SubmissionResponseSlice;
import com.dev.codearena.models.Submission;
import com.dev.codearena.models.enums.Language;


public interface SubmissionService {
    Submission createSubmission(String username, String slug, String sourceCode, Language language);
    SubmissionResponseSlice getAllSubmissions(String username, Long cursorId, Integer size);
    Submission getSubmissionByUser_UsernameAndId(String username, Long id);
    boolean existsById(Long id);
}
