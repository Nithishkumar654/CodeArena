package com.dev.codearena.judging.piston;

import com.dev.codearena.models.enums.Verdict;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class ExecutionJudgeTest {

    @Test
    void returnsRuntimeErrorWhenOutputMatchesButExitCodeIsOne() {
        var run = new PistonExecuteResponse.Run(1, "5\n", "", null);
        Verdict verdict = ExecutionJudge.judge("5", run);
        assertEquals(Verdict.RUNTIME_ERROR, verdict);
    }
}
