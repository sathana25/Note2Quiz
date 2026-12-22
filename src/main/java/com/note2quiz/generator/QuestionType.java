package com.note2quiz.generator;

/** The kinds of question the generator can produce. */
public enum QuestionType {
    /** Multiple choice: four distinct options, exactly one correct. */
    MCQ,
    /** Fill in the blank: the prompt contains "_____" and the answer is typed. */
    BLANK
}
