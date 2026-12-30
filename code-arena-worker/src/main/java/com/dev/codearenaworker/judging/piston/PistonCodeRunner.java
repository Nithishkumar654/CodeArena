package com.dev.codearenaworker.judging.piston;

import com.dev.codearenaworker.judging.CodeRunner;
import com.dev.codearenaworker.judging.ExecutionRequest;
import com.dev.codearenaworker.judging.ExecutionResult;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@AllArgsConstructor
public class PistonCodeRunner implements CodeRunner {

    private final PistonClient pistonClient;

    @Override
    public ExecutionResult execute(ExecutionRequest request) {
        var file = new PistonExecuteRequest.SourceFile(request.fileName(), request.sourceCode());
        var pistonRequest = new PistonExecuteRequest(
                request.runtimeLanguage(),
                request.runtimeVersion(),
                List.of(file),
                request.stdin(),
                request.runTimeoutMs(),
                request.runMemoryLimitBytes()
        );
        PistonExecuteResponse response = pistonClient.execute(pistonRequest);
        return new ExecutionResult(
                toStageResult(response.compile()),
                toStageResult(response.run())
        );
    }

    private static ExecutionResult.StageResult toStageResult(PistonExecuteResponse.Stage stage) {
        if (stage == null) return null;
        return new ExecutionResult.StageResult(
                stage.code(),
                stage.stdout(),
                stage.stderr(),
                stage.signal(),
                stage.status(),
                stage.message(),
                stage.wallTimeMs(),
                stage.cpuTimeMs(),
                stage.memoryBytes()
        );
    }
}
