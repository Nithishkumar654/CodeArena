package com.dev.codearenaworker.judging;

import com.dev.codearenacommon.language.LanguageRegistry;
import com.dev.codearenacommon.language.LanguageSpec;
import com.dev.codearenacommon.models.Submission;
import com.dev.codearenacommon.models.TestCase;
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
        long memoryLimitBytes = submission.getProblem().getMemoryLimitMb() * 1024L * 1024L;
        var request = new ExecutionRequest(
                spec.runtimeLanguage(),
                spec.runtimeVersion(),
                spec.fileName(),
                submission.getSourceCode(),
                testcase.getInput(),
                submission.getProblem()
                          .getTimeLimitMs(),
                memoryLimitBytes
        );

        ExecutionResult result = codeRunner.execute(request);
        return ExecutionJudge.judge(testcase.getExpectedOutput(), result, memoryLimitBytes);
    }
}
