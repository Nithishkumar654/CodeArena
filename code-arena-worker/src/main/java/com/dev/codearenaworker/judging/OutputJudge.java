package com.dev.codearenaworker.judging;

import com.dev.codearenacommon.models.enums.Verdict;

public final class OutputJudge {
    private OutputJudge() {}

    public static Verdict compare(String expected, String actual) {
        return withoutFinalNewline(expected).equals(withoutFinalNewline(actual))
                ? Verdict.ACCEPTED
                : Verdict.WRONG_ANSWER;
    }

    private static String withoutFinalNewline(String text) {
        if (text.endsWith("\r\n")) {
            return text.substring(0, text.length() - 2);
        }
        if (text.endsWith("\n")) {
            return text.substring(0, text.length() - 1);
        }
        return text;
    }
}