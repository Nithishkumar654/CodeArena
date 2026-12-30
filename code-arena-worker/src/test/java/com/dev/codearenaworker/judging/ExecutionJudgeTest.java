package com.dev.codearenaworker.judging;

import com.dev.codearenacommon.models.enums.Verdict;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ExecutionJudgeTest {

    @Test
    void returnsRuntimeErrorWhenOutputMatchesButExitCodeIsOne() {
        var run = new ExecutionResult.StageResult(1, "5\n", "", null, null, null, 12L, 10L, 1024L);
        JudgeResult judge = ExecutionJudge.judge("5", new ExecutionResult(null, run));
        assertEquals(Verdict.RUNTIME_ERROR, judge.verdict());
    }

    @Test
    void returnsTimeLimitExceededWhenPistonStatusIsToAndCodeIsNull() {
        var run = new ExecutionResult.StageResult(null, null, null, "SIGKILL", "TO", "Time limit exceeded", 421L, 406L, 4020000L);
        JudgeResult judge = ExecutionJudge.judge("5", new ExecutionResult(null, run));
        assertEquals(Verdict.TIME_LIMIT_EXCEEDED, judge.verdict());
        assertEquals("", judge.actualOutput());
        assertEquals(421L, judge.executionTimeMs());
    }

    @Test
    void returnsOutputLimitExceededWhenPistonStatusIsOl() {
        var run = new ExecutionResult.StageResult(null, "lots...", "", "SIGKILL", "OL", "Output limit exceeded", 50L, 40L, 1024L);
        JudgeResult judge = ExecutionJudge.judge("5", new ExecutionResult(null, run));
        assertEquals(Verdict.OUTPUT_LIMIT_EXCEEDED, judge.verdict());
    }

    @Test
    void returnsCompilationErrorWhenCompileStageFails() {
        var compile = new ExecutionResult.StageResult(1, "", "syntax error", null, null, null, 20L, 15L, 2048L);
        JudgeResult judge = ExecutionJudge.judge("5", new ExecutionResult(compile, null));
        assertEquals(Verdict.COMPILATION_ERROR, judge.verdict());
        assertEquals("syntax error", judge.compilationOutput());
    }

    @Test
    void returnsMemoryLimitExceededWhenKilledAtConfiguredLimit() {
        var run = new ExecutionResult.StageResult(137, "", "Killed", null, "RE", "Exited with error status 137", 194L, 82L, 67_108_000L);
        JudgeResult judge = ExecutionJudge.judge("5", new ExecutionResult(null, run), 67_108_864L);
        assertEquals(Verdict.MEMORY_LIMIT_EXCEEDED, judge.verdict());
    }

    @Test
    void returnsRuntimeErrorWhenKilledWellBelowMemoryLimit() {
        var run = new ExecutionResult.StageResult(137, "", "Killed", null, "RE", "Exited with error status 137", 50L, 20L, 10_000_000L);
        JudgeResult judge = ExecutionJudge.judge("5", new ExecutionResult(null, run), 67_108_864L);
        assertEquals(Verdict.RUNTIME_ERROR, judge.verdict());
    }
}