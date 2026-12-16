package com.dev.codearena.judging.piston;

import com.dev.codearena.judging.ExecutionResult;
import com.dev.codearena.models.enums.Verdict;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import com.dev.codearena.judging.ExecutionJudge;

public class ExecutionJudgeTest {

    @Test
    void returnsRuntimeErrorWhenOutputMatchesButExitCodeIsOne() {
        var run = new ExecutionResult.StageResult(1, "5\n", "", null, "", "", 0L, 0L, 0L);
        Verdict verdict = ExecutionJudge.judge("5", run);
        assertEquals(Verdict.RUNTIME_ERROR, verdict);
    }
}
