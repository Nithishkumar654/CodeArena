package com.dev.codearena.judging.piston;

import com.dev.codearena.judging.OutputJudge;
import com.dev.codearena.models.enums.Verdict;

public final class ExecutionJudge {
    private ExecutionJudge() {}

    public static Verdict judge(String expected, PistonExecuteResponse.Run run) {
        if (!Integer.valueOf(0).equals(run.code()))
            return Verdict.RUNTIME_ERROR;

        return OutputJudge.compare(expected, run.stdout());
    }
}
