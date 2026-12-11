package com.dev.codearena.judging;

import com.dev.codearena.exceptions.InvalidRequestException;
import com.dev.codearena.judging.piston.ExecutionJudge;
import com.dev.codearena.judging.piston.PistonClient;
import com.dev.codearena.judging.piston.PistonExecuteRequest;
import com.dev.codearena.models.Submission;
import com.dev.codearena.models.TestCase;
import com.dev.codearena.models.enums.Language;
import com.dev.codearena.models.enums.Verdict;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class JudgingService {
    private final PistonClient pistonClient;

    public JudgeResult judgeTestCase(Submission submission, TestCase testcase) {
        if (submission.getLanguage() != Language.PYTHON)
            throw new InvalidRequestException("Judger currently supports PYTHON");
        var file = new PistonExecuteRequest.SourceFile(
                "main.py", submission.getSourceCode()
        );
        var request = new PistonExecuteRequest(
                "python", "3.12.0",
                List.of(file), testcase.getInput()
        );

        var run = pistonClient.execute(request).run();
        Verdict verdict = ExecutionJudge.judge(testcase.getExpectedOutput(), run);
        return new JudgeResult(verdict, run.stdout(), run.stderr());
    }
}
