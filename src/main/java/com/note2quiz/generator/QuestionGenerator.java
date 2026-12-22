package com.note2quiz.generator;

import java.util.Random;

/**
 * Turns study notes into quiz questions using rules only (no AI).
 *
 * <p>This is milestone 0 of Note2Quiz. The full design is in {@code docs/designs/note2quiz.md};
 * {@code QuestionGeneratorTest} is the executable version of the rules below. Make the tests pass.
 *
 * <h2>Rules</h2>
 *
 * <ol>
 *   <li><b>Lines.</b> Split the notes on line breaks. Line numbers are 1-based. Blank lines are ignored
 *       and not reported. Every other line gets exactly one {@link LineReport}. A line longer than
 *       {@link #MAX_LINE_LENGTH} characters is {@link LineStatus#LINE_TOO_LONG} and nothing else is
 *       done with it. Before matching, strip a leading bullet marker: {@code "- "}, {@code "* "},
 *       {@code "• "} or a number like {@code "1. "}.</li>
 *
 *   <li><b>Definitions.</b> A line is a definition when it splits, at the first {@code ":"},
 *       {@code " - "} or {@code " — "}, into a term of 1 to 6 words and a non-empty definition
 *       (both trimmed). A term longer than {@link #MAX_TERM_LENGTH} characters makes the line
 *       {@link LineStatus#TERM_TOO_LONG}. A term (case-insensitive) or a definition text
 *       (case-insensitive) already seen on an earlier line makes the line
 *       {@link LineStatus#DUPLICATE}; the first occurrence wins.</li>
 *
 *   <li><b>Multiple choice</b> (only when there are at least {@link #MIN_DEFINITIONS_FOR_MCQ}
 *       distinct definitions). Each definition can produce:
 *       <ul>
 *         <li>a forward MCQ: prompt {@code "What is <term>?"}, answer = its definition, the 3 wrong
 *             options = definitions of 3 other terms;</li>
 *         <li>a reverse MCQ: prompt {@code "Which term means: <definition>"}, answer = the term, the 3
 *             wrong options = 3 other terms.</li>
 *       </ul>
 *       The 4 options are distinct (case-insensitive), contain the answer, and are shuffled using the
 *       given {@link Random}.</li>
 *
 *   <li><b>Fallback</b> (fewer than {@link #MIN_DEFINITIONS_FOR_MCQ} distinct definitions): each
 *       definition produces a BLANK question with prompt {@code "_____ : <definition>"} and the term
 *       as the answer.</li>
 *
 *   <li><b>Blanks from prose.</b> Every line that is not a definition is split into sentences after
 *       {@code .}, {@code ?} or {@code !} followed by whitespace. A sentence that contains a known term
 *       (whole word, case-insensitive) or a {@code **bold**} phrase produces one BLANK question:
 *       the longest such term or phrase (first one if tied) is replaced by {@code "_____"}, any
 *       remaining {@code **} markers are removed, and the answer is the term as written in its
 *       definition (or the bold text). A bold phrase longer than {@link #MAX_TERM_LENGTH} characters
 *       is ignored; if that leaves the line with nothing, it is {@link LineStatus#TERM_TOO_LONG}.</li>
 *
 *   <li><b>Choosing questions.</b> At most {@code maxQuestions} questions are returned. Pick for
 *       variety: no term is used a second time until every term that has a candidate question has
 *       been used once. Use the given {@link Random} for every random choice, so the same notes, seed
 *       and maximum always give an identical result.</li>
 *
 *   <li><b>Line statuses.</b> {@link LineStatus#PRODUCED} if at least one chosen question came from the
 *       line; {@link LineStatus#NOT_SELECTED} if it had candidates but none were chosen;
 *       {@link LineStatus#NO_STRUCTURE} if it had no candidates and no other status applies.</li>
 * </ol>
 */
public class QuestionGenerator {

    public static final int DEFAULT_MAX_QUESTIONS = 10;
    public static final int MAX_LINE_LENGTH = 500;
    public static final int MAX_TERM_LENGTH = 200;
    public static final int MIN_DEFINITIONS_FOR_MCQ = 4;
    public static final String BLANK = "_____";

    /** Generates up to {@link #DEFAULT_MAX_QUESTIONS} questions. */
    public GenerationResult generate(String notes, Random random) {
        return generate(notes, random, DEFAULT_MAX_QUESTIONS);
    }

    /**
     * Generates up to {@code maxQuestions} questions from {@code notes}.
     *
     * @throws IllegalArgumentException if {@code maxQuestions} is less than 1
     */
    public GenerationResult generate(String notes, Random random, int maxQuestions) {
        // TODO(milestone 0): implement the rules in the class comment until QuestionGeneratorTest passes.
        throw new UnsupportedOperationException("QuestionGenerator is not implemented yet");
    }
}
