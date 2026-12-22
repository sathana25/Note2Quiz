package com.note2quiz.generator;

import java.util.List;

/**
 * One generated question.
 *
 * @param type          MCQ or BLANK
 * @param prompt        the text shown to the student, e.g. "What is Encapsulation?" or "_____ : bundling data with methods"
 * @param correctAnswer the right answer, exactly as it appears in {@code options} for an MCQ
 * @param options       for an MCQ, the 4 distinct options in display (shuffled) order; for a BLANK, an empty list
 * @param sourceLineNo  1-based line number in the original notes this question came from
 * @param sourceText    that line's original text, shown on the results screen when the answer is wrong
 * @param term          the term the question tests (used for "weakest terms" stats later)
 */
public record Question(
        QuestionType type,
        String prompt,
        String correctAnswer,
        List<String> options,
        int sourceLineNo,
        String sourceText,
        String term) {

    public Question {
        options = List.copyOf(options);
    }
}
