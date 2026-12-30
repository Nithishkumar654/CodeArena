package com.dev.codearenaworker.judging.piston;

import com.dev.codearenaworker.judging.ExecutionJudge;
import com.dev.codearenaworker.judging.ExecutionRequest;
import com.dev.codearenacommon.models.enums.Verdict;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PistonClientIT {

    @Test
    void executesPythonSumProgram() {
        var runner = new PistonCodeRunner(new PistonClient("http://localhost:2000"));
        var request = new ExecutionRequest(
                "python",
                "3.12.0",
                "main.py",
                """
                a, b = map(int, input().split())
                print(a + b)
                """,
                "-3 8\n",
                2000,
                256L * 1024 * 1024
        );

        var result = runner.execute(request);

        assertEquals(0, result.run().code(), () -> "Python stderr: " + result.run().stderr());
        assertEquals("5\n", result.run().stdout());
        assertEquals(Verdict.ACCEPTED, ExecutionJudge.judge("5", result).verdict());
    }
}