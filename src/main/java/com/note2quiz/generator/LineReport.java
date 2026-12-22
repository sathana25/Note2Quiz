package com.note2quiz.generator;

/**
 * The outcome for one non-blank line of the notes. Blank (whitespace-only) lines are not reported.
 *
 * @param lineNo 1-based line number
 * @param text   the line's original text
 * @param status what happened to it
 */
public record LineReport(int lineNo, String text, LineStatus status) {
}
