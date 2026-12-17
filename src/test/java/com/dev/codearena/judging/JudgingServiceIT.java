package com.dev.codearena.judging;

import com.dev.codearena.judging.piston.PistonClient;
import com.dev.codearena.models.Problem;
import com.dev.codearena.models.Submission;
import com.dev.codearena.models.TestCase;
import com.dev.codearena.models.enums.Language;
import com.dev.codearena.models.enums.Verdict;
import lombok.AllArgsConstructor;
import org.aspectj.apache.bcel.classfile.Code;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.junit.jupiter.api.Assertions.assertEquals;

@AllArgsConstructor
class JudgingServiceIT {

    private final CodeRunner codeRunner;
    private final LanguageRegistry registry;

    @Test
    void returnsWrongAnswerWhenProgramPrintsSevenButEightExpected() {
        var judgingService = new JudgingService(codeRunner, registry);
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

        Verdict verdict = judgingService.judgeTestCase(submission,
                                                testCase)
                                        .verdict();
        assertEquals(Verdict.WRONG_ANSWER,
                verdict);
    }
}
