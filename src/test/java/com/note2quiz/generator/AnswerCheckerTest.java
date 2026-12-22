package com.note2quiz.generator;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class AnswerCheckerTest {

    @Test
    void exactAnswerIsCorrect() {
        assertThat(AnswerChecker.isCorrect("Chlorophyll", "Chlorophyll")).isTrue();
    }

    @Test
    void caseDoesNotMatter() {
        assertThat(AnswerChecker.isCorrect("Calvin cycle", "CALVIN CYCLE")).isTrue();
    }

    @Test
    void extraWhitespaceDoesNotMatter() {
        assertThat(AnswerChecker.isCorrect("Calvin cycle", "  calvin    cycle ")).isTrue();
    }

    @Test
    void punctuationAtTheEndsDoesNotMatter() {
        assertThat(AnswerChecker.isCorrect("Photosynthesis", "photosynthesis.")).isTrue();
        assertThat(AnswerChecker.isCorrect("Cell", "\"cell\"")).isTrue();
    }

    @Test
    void aDifferentAnswerIsWrong() {
        assertThat(AnswerChecker.isCorrect("Stomata", "Chlorophyll")).isFalse();
    }

    @Test
    void pluralsCountAsWrongInV1() {
        assertThat(AnswerChecker.isCorrect("Cell", "cells")).isFalse();
    }

    @Test
    void missingOrBlankAnswersAreWrong() {
        assertThat(AnswerChecker.isCorrect("Cell", null)).isFalse();
        assertThat(AnswerChecker.isCorrect("Cell", "   ")).isFalse();
    }
}
