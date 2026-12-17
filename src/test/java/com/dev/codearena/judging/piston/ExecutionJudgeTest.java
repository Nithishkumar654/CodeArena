package com.dev.codearena.judging.piston;

import com.dev.codearena.judging.ExecutionResult;
import com.dev.codearena.judging.JudgeResult;
import com.dev.codearena.models.enums.Verdict;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import com.dev.codearena.judging.ExecutionJudge;

public class ExecutionJudgeTest {

    @Test
    void returnsRuntimeErrorWhenOutputMatchesButExitCodeIsOne() {
        var compile = new ExecutionResult.StageResult(0, "", "", "", "", "", 0L, 0L, 0L);
        var run = new ExecutionResult.StageResult(1, "5\n", "", null, "", "", 0L, 0L, 0L);
        ExecutionResult result = new ExecutionResult(compile, run);
        JudgeResult judge = ExecutionJudge.judge("5", result);
        assertEquals(Verdict.RUNTIME_ERROR, judge.verdict());
    }
}
