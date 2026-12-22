package com.note2quiz.generator;

/**
 * What happened to one non-blank line of the notes. This is the single list of statuses
 * shared by the generator, the API and the note editor.
 */
public enum LineStatus {
    /** At least one question in this quiz came from this line. */
    PRODUCED,
    /** The line could have produced a question, but the quiz was already full (max questions). */
    NOT_SELECTED,
    /** No definition, known term or bold phrase was found. */
    NO_STRUCTURE,
    /** The line is longer than {@link QuestionGenerator#MAX_LINE_LENGTH} characters and was skipped. */
    LINE_TOO_LONG,
    /** The line defines a term, or uses a definition text, that an earlier line already defined. */
    DUPLICATE,
    /** The line's term or bold phrase is longer than {@link QuestionGenerator#MAX_TERM_LENGTH} characters. */
    TERM_TOO_LONG
}
