package com.dev.codearena.services.implementation;

import com.dev.codearena.exceptions.ResourceNotFoundException;
import com.dev.codearena.models.Problem;
import com.dev.codearena.models.TestCase;
import com.dev.codearena.models.TestCaseResult;
import com.dev.codearena.repositories.ProblemRepository;
import com.dev.codearena.repositories.TestCaseRepository;
import com.dev.codearena.repositories.TestCaseResultRepository;
import com.dev.codearena.services.SubmissionService;
import com.dev.codearena.services.TestCaseService;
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
