package com.dev.codearena.services.implementation;

import com.dev.codearena.exceptions.ResourceNotFoundException;
import com.dev.codearena.models.TestCaseResult;
import com.dev.codearena.repositories.TestCaseResultRepository;
import com.dev.codearena.services.SubmissionService;
import com.dev.codearena.services.TestCaseService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class TestCaseServiceImpl implements TestCaseService {

    private final SubmissionService  submissionService;
    private final TestCaseResultRepository testCaseResultRepository;

    @Override
    public List<TestCaseResult> getSubmissionResults(Long submissionId) {
        if(!submissionService.existsById(submissionId))
            throw new ResourceNotFoundException("Submission Not Found");
        return testCaseResultRepository.findBySubmission_IdOrderByTestCase_SeqNumberAsc(submissionId);
    }
}
