package com.dev.codearena.judging;

import com.dev.codearena.judging.piston.PistonClient;
import com.dev.codearena.models.Submission;
import com.dev.codearena.models.TestCase;
import com.dev.codearena.models.enums.Language;
import com.dev.codearena.models.enums.Verdict;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class JudgingServiceIT {

    @Test
    void returnsWrongAnswerWhenProgramPrintsSevenButEightExpected() {
        var pistonClient = new PistonClient("http://localhost:2000");
        var judgingService = new JudgingService(pistonClient);
        var submission = Submission.builder()
                                   .language(Language.PYTHON)
                                   .sourceCode("print(int(input()) + 1)")
                                   .build();
        var testCase = new TestCase();
        testCase.setInput("6\n");
        testCase.setExpectedOutput("8\n");

        Verdict verdict = judgingService.judgeTestCase(submission,
                                                testCase)
                                        .verdict();
        assertEquals(Verdict.WRONG_ANSWER,
                verdict);
    }
}
