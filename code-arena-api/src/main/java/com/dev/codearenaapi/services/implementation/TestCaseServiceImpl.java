package com.dev.codearenaapi.services.implementation;

import com.dev.codearenacommon.exceptions.ResourceNotFoundException;
import com.dev.codearenacommon.models.Problem;
import com.dev.codearenacommon.models.TestCase;
import com.dev.codearenacommon.models.TestCaseResult;
import com.dev.codearenacommon.repositories.ProblemRepository;
import com.dev.codearenacommon.repositories.TestCaseRepository;
import com.dev.codearenacommon.repositories.TestCaseResultRepository;
import com.dev.codearenaapi.services.SubmissionService;
import com.dev.codearenaapi.services.TestCaseService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@AllArgsConstructor
public class TestCaseServiceImpl implements TestCaseService {

    private final SubmissionService submissionService;
    private final TestCaseResultRepository testCaseResultRepository;
    private final TestCaseRepository testCaseRepository;
    private final ProblemRepository problemRepository;

    @Override
    @Transactional
    public TestCase createTestCase(String slug,
                                   String input,
                                   String expectedOutput,
                                   Boolean isSample,
                                   String explanation) {

        Problem problem = problemRepository.findBySlugForUpdate(slug)
                                           .orElseThrow(() -> new ResourceNotFoundException("Problem not found"));
        int nextSeqNumber = testCaseRepository.findMaxSeqNumber(problem.getId()) + 1;

        TestCase testCase = TestCase.builder()
                                    .seqNumber(nextSeqNumber)
                                    .input(input)
                                    .expectedOutput(expectedOutput)
                                    .explanation(explanation)
                                    .problem(problem)
                                    .isSample(isSample)
                                    .build();

        return testCaseRepository.save(testCase);
    }

    @Override
    public List<TestCaseResult> getSubmissionResults(Long submissionId) {
        if (!submissionService.existsById(submissionId)) throw new ResourceNotFoundException("Submission Not Found");
        return testCaseResultRepository.findBySubmission_IdOrderByTestCase_SeqNumberAsc(submissionId);
    }

    @Override
    public List<TestCase> getSampleCases(String slug) {
        Problem problem = problemRepository.findBySlug(slug)
                                           .orElseThrow(() -> new ResourceNotFoundException("Problem not found"));
        return testCaseRepository
                .findByProblem_IdAndIsSampleTrueOrderBySeqNumberAsc(problem.getId());
    }
}
