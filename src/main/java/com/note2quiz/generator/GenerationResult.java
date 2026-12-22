package com.note2quiz.generator;

import java.util.List;

/**
 * Everything one generation run produces.
 *
 * @param questions  the quiz questions, at most the requested maximum
 * @param lineReport one entry per non-blank line, in line order
 */
public record GenerationResult(List<Question> questions, List<LineReport> lineReport) {

    public GenerationResult {
        questions = List.copyOf(questions);
        lineReport = List.copyOf(lineReport);
    }
}
