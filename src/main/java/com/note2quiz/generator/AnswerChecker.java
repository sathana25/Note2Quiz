package com.note2quiz.generator;

/**
 * Decides whether a typed answer to a BLANK question is correct.
 *
 * <p>Rule: compare after normalizing both sides — trim, lower-case (Locale.ROOT), collapse runs of
 * whitespace to one space, and remove punctuation at the start and end. A {@code null} or blank
 * answer is never correct.
 *
 * <p>Known limitation (by design, v1): plurals, articles ("the cell" vs "cell") and typos count as wrong.
 */
public final class AnswerChecker {

    private AnswerChecker() {
    }

    public static boolean isCorrect(String expected, String given) {
        // TODO(milestone 0): implement until AnswerCheckerTest passes.
        throw new UnsupportedOperationException("AnswerChecker is not implemented yet");
    }
}
