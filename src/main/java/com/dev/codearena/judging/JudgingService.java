package com.dev.codearena.judging;

import com.dev.codearena.exceptions.InvalidRequestException;
import com.dev.codearena.models.Submission;
import com.dev.codearena.models.TestCase;
import com.dev.codearena.models.enums.Language;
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

        var run = codeRunner.execute(request).run();
        Verdict verdict = ExecutionJudge.judge(testcase.getExpectedOutput(), run);
        return new JudgeResult(verdict,
                run.stdout(),
                run.stderr());
    }
}
