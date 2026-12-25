package com.dev.codearenaworker.judging;


import com.dev.codearenacommon.models.enums.Verdict;

import java.util.Objects;

public final class ExecutionJudge {
    private ExecutionJudge() {
    }

    public static JudgeResult judge(String expected,
                                    ExecutionResult result) {
        ExecutionResult.StageResult compile = result.compile();
        if (compile != null && (!Integer.valueOf(0)
                                        .equals(compile.code()) || compile.status() != null)) {
            String compileOut = firstNonBlank(compile.stderr(),
                    compile.stdout(),
                    compile.message());
            return new JudgeResult(
                    Verdict.COMPILATION_ERROR,
                    "",
                    "",
                    0L,
                    0L,
                    compileOut
            );
        }
        ExecutionResult.StageResult run = result.run();
        if (run == null) throw new IllegalStateException("Execution result missing run stage");
        String stdout = Objects.requireNonNullElse(run.stdout(),
                "");
        String stderr = Objects.requireNonNullElse(run.stderr(),
                "");
        Verdict verdict = mapRunVerdict(expected,
                run,
                stdout);
        return new JudgeResult(verdict,
                stdout,
                stderr,
                run.wallTimeMs(),
                run.memoryBytes(),
                null);
    }

    private static Verdict mapRunVerdict(String expected,
                                         ExecutionResult.StageResult run,
                                         String stdout) {
        String status = run.status();
        if ("TO".equals(status)) return Verdict.TIME_LIMIT_EXCEEDED;
        if ("OL".equals(status)) return Verdict.OUTPUT_LIMIT_EXCEEDED;
        if ("RE".equals(status) || !Integer.valueOf(0).equals(run.code())) return Verdict.RUNTIME_ERROR;
        return OutputJudge.compare(expected,
                stdout);
    }

    private static String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value;
            }
        }
        return "";
    }
}
