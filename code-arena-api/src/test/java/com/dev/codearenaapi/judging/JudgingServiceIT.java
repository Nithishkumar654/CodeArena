package com.dev.codearenaapi.judging;

import com.dev.codearenaapi.judging.piston.PistonClient;
import com.dev.codearenaapi.judging.piston.PistonCodeRunner;
import com.dev.codearenaapi.models.Problem;
import com.dev.codearenaapi.models.Submission;
import com.dev.codearenaapi.models.TestCase;
import com.dev.codearenaapi.models.enums.Language;
import com.dev.codearenaapi.models.enums.Verdict;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class JudgingServiceIT {

    @Test
    void returnsWrongAnswerWhenProgramPrintsSevenButEightExpected() {
        var codeRunner = new PistonCodeRunner(new PistonClient("http://localhost:2000"));
        var judgingService = new JudgingService(codeRunner, new LanguageRegistry());
        var problem = Problem.builder()
                             .timeLimitMs(2000)
                             .build();
        var submission = Submission.builder()
                                   .problem(problem)
                                   .language(Language.PYTHON)
                                   .sourceCode("print(int(input()) + 1)")
                                   .build();
        var testCase = new TestCase();
        testCase.setInput("6\n");
        testCase.setExpectedOutput("8\n");

        Verdict verdict = judgingService.judgeTestCase(submission, testCase).verdict();
        assertEquals(Verdict.WRONG_ANSWER, verdict);
    }
}