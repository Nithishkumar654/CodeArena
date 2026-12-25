package com.dev.codearenaworker.judging;

import com.dev.codearenacommon.models.enums.Verdict;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class OutputJudgeTest {
    @Test
    void acceptsOutputWithOneFinalNewline() {
        assertEquals(Verdict.ACCEPTED,
                OutputJudge.compare("5",
                        "5\n"));
    }

    @Test
    void rejectsIncorrectOutput() {
        assertEquals(Verdict.WRONG_ANSWER,
                OutputJudge.compare("5",
                        "-11\n"));
    }
}