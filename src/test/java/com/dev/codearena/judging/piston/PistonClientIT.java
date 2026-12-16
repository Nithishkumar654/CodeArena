package com.dev.codearena.judging.piston;

import com.dev.codearena.models.enums.Verdict;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PistonClientIT {

    @Test
    void executesPythonSumProgram() {
        var client = new PistonClient("http://localhost:2000");

        var file = new PistonExecuteRequest.SourceFile("main.py", """
                a, b = map(int, input().split())
                print(a + b)
                """);
        var request = new PistonExecuteRequest(
                "python", "3.12.0", List.of(file), "-3 8\n", 2000
        );

        var run = client.execute(request).run();

        assertEquals(0, run.code(), () -> "Python stderr: " + run.stderr());
        assertEquals("5\n", run.stdout());
//        assertEquals(Verdict.ACCEPTED, ExecutionJudge.judge("5", run));
    }
}