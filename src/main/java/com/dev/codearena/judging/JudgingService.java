package com.dev.codearena.judging;

import com.dev.codearena.models.Submission;
import com.dev.codearena.models.TestCase;
import com.dev.codearena.models.enums.Verdict;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class JudgingService {
    private final CodeRunner codeRunner;
    private final LanguageRegistry registry;

    public JudgeResult judgeTestCase(Submission submission,
                                     TestCase testcase) {
        LanguageSpec spec = registry.getRequired(submission.getLanguage());
        var request = new ExecutionRequest(
                spec.runtimeLanguage(),
                spec.runtimeVersion(),
                spec.fileName(),
                submission.getSourceCode(),
                testcase.getInput(),
                submission.getProblem()
                          .getTimeLimitMs()
        );

        ExecutionResult result = codeRunner.execute(request);
        return ExecutionJudge.judge(testcase.getExpectedOutput(), result);
    }
}
