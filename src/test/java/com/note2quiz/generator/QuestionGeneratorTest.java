package com.note2quiz.generator;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * The executable spec for {@link QuestionGenerator}. Rules are described in the class comment of
 * QuestionGenerator and in docs/designs/note2quiz.md.
 */
class QuestionGeneratorTest {

    private static final long SEED = 42L;

    private final QuestionGenerator generator = new QuestionGenerator();

    /** Definitions in notes/structured.txt, in file order. */
    private static final Map<String, String> STRUCTURED_DEFINITIONS = Map.ofEntries(
            Map.entry("Class", "a blueprint that describes the fields and methods of objects"),
            Map.entry("Object", "an instance of a class created at runtime"),
            Map.entry("Encapsulation", "hiding an object's fields behind methods that control access"),
            Map.entry("Inheritance", "a class reusing and extending the members of another class"),
            Map.entry("Polymorphism", "one interface used for many different underlying forms"),
            Map.entry("Abstraction", "exposing only essential behaviour and hiding the details"),
            Map.entry("Interface", "a contract listing methods that a class promises to implement"),
            Map.entry("Constructor", "a special method that runs when an object is created"),
            Map.entry("Method overloading", "several methods with the same name but different parameters"),
            Map.entry("Method overriding", "a subclass replacing a method inherited from its parent"),
            Map.entry("Static member", "a field or method that belongs to the class rather than to any object"),
            Map.entry("Access modifier", "a keyword such as public or private that controls visibility"));

    // ---------------------------------------------------------------- structured sample (the assignment)

    @Nested
    class StructuredSample {

        @Test
        void producesTheDefaultTenQuestions() {
            GenerationResult result = generator.generate(read("structured.txt"), new Random(SEED));

            assertThat(result.questions()).hasSize(QuestionGenerator.DEFAULT_MAX_QUESTIONS);
        }

        @Test
        void everyQuestionIsAnMcqWithFourDistinctOptionsIncludingTheAnswer() {
            GenerationResult result = generator.generate(read("structured.txt"), new Random(SEED));

            for (Question q : result.questions()) {
                assertThat(q.type()).isEqualTo(QuestionType.MCQ);
                assertThat(q.options()).hasSize(4).contains(q.correctAnswer());
                assertThat(q.options().stream().map(String::toLowerCase).distinct()).hasSize(4);
            }
        }

        @Test
        void tenQuestionsFromTwelveTermsNeverRepeatATerm() {
            GenerationResult result = generator.generate(read("structured.txt"), new Random(SEED));

            assertThat(result.questions().stream().map(Question::term).distinct()).hasSize(10);
        }

        @Test
        void lineStatusesShowWhatWasUsedAndWhatWasLeftOut() {
            GenerationResult result = generator.generate(read("structured.txt"), new Random(SEED));

            assertThat(result.lineReport()).hasSize(13); // 14 lines minus 1 blank line
            assertThat(statusOf(result, 1)).isEqualTo(LineStatus.NO_STRUCTURE); // "# Java OOP basics"
            assertThat(countStatus(result, LineStatus.PRODUCED)).isEqualTo(10);
            assertThat(countStatus(result, LineStatus.NOT_SELECTED)).isEqualTo(2);
        }

        @Test
        void forwardAndReverseMcqsUseTheRightAnswersAndDistractors() {
            // A high maximum lets every candidate through: 12 forward + 12 reverse.
            GenerationResult result = generator.generate(read("structured.txt"), new Random(SEED), 50);

            List<Question> forward = result.questions().stream()
                    .filter(q -> q.prompt().startsWith("What is ")).toList();
            List<Question> reverse = result.questions().stream()
                    .filter(q -> q.prompt().startsWith("Which term means: ")).toList();
            assertThat(forward).hasSize(12);
            assertThat(reverse).hasSize(12);

            for (Question q : forward) {
                assertThat(q.prompt()).isEqualTo("What is " + q.term() + "?");
                assertThat(q.correctAnswer()).isEqualTo(STRUCTURED_DEFINITIONS.get(q.term()));
                assertThat(STRUCTURED_DEFINITIONS.values()).containsAll(q.options());
            }
            for (Question q : reverse) {
                assertThat(q.prompt()).isEqualTo("Which term means: " + STRUCTURED_DEFINITIONS.get(q.term()));
                assertThat(q.correctAnswer()).isEqualTo(q.term());
                assertThat(STRUCTURED_DEFINITIONS.keySet()).containsAll(q.options());
            }
        }

        @Test
        void bulletsAreStrippedButSourceTextKeepsTheOriginalLine() {
            GenerationResult result = generator.generate(read("structured.txt"), new Random(SEED), 50);

            Question interfaceQuestion = result.questions().stream()
                    .filter(q -> q.term().equals("Interface")).findFirst().orElseThrow();
            assertThat(interfaceQuestion.sourceLineNo()).isEqualTo(9);
            assertThat(interfaceQuestion.sourceText())
                    .isEqualTo("- Interface: a contract listing methods that a class promises to implement");

            assertThat(result.questions()).extracting(Question::term)
                    .contains("Method overloading", "Static member", "Access modifier");
        }
    }

    // ---------------------------------------------------------------- definitions

    @Nested
    class Definitions {

        @Test
        void colonDashAndEmDashSeparatorsAllWork() {
            String notes = """
                    Alpha: first letter
                    Beta - second letter
                    Gamma — third letter
                    Delta: fourth letter
                    """;
            GenerationResult result = generator.generate(notes, new Random(SEED), 50);

            assertThat(result.questions()).extracting(Question::term)
                    .containsOnly("Alpha", "Beta", "Gamma", "Delta");
            assertThat(result.questions()).filteredOn(q -> q.prompt().equals("What is Gamma?"))
                    .singleElement()
                    .extracting(Question::correctAnswer).isEqualTo("third letter");
        }

        @Test
        void aTermOfMoreThanSixWordsIsNotADefinition() {
            String notes = "This part before the colon is seven: words long";

            GenerationResult result = generator.generate(notes, new Random(SEED));

            assertThat(result.questions()).isEmpty();
            assertThat(statusOf(result, 1)).isEqualTo(LineStatus.NO_STRUCTURE);
        }

        @Test
        void duplicateTermsAndDefinitionsAreSkippedAndNotCounted() {
            String notes = """
                    Atom: the smallest unit of an element
                    ATOM: something else entirely
                    Molecule: the smallest unit of an element
                    Ion: a charged atom
                    Isotope: same element with a different number of neutrons
                    """;
            GenerationResult result = generator.generate(notes, new Random(SEED), 50);

            assertThat(statusOf(result, 2)).isEqualTo(LineStatus.DUPLICATE); // repeated term
            assertThat(statusOf(result, 3)).isEqualTo(LineStatus.DUPLICATE); // repeated definition text
            // Only 3 distinct definitions remain, so there are no MCQs: everything falls back to blanks.
            assertThat(result.questions()).extracting(Question::type).containsOnly(QuestionType.BLANK);
            assertThat(result.questions()).extracting(Question::term)
                    .containsExactlyInAnyOrder("Atom", "Ion", "Isotope");
        }

        @Test
        void fewerThanFourDefinitionsFallBackToBlanks() {
            GenerationResult result = generator.generate(read("mixed.txt"), new Random(SEED), 50);

            assertThat(result.questions()).extracting(Question::type).containsOnly(QuestionType.BLANK);
            assertThat(result.questions()).filteredOn(q -> q.sourceLineNo() == 2)
                    .singleElement()
                    .satisfies(q -> {
                        assertThat(q.prompt()).isEqualTo("_____ : the green pigment that absorbs light");
                        assertThat(q.correctAnswer()).isEqualTo("Chlorophyll");
                        assertThat(q.options()).isEmpty();
                    });
        }
    }

    // ---------------------------------------------------------------- blanks from prose

    @Nested
    class ProseBlanks {

        @Test
        void eachSentenceWithAKnownTermOrBoldPhraseBecomesOneBlank() {
            GenerationResult result = generator.generate(read("mixed.txt"), new Random(SEED), 50);

            assertThat(result.questions()).filteredOn(q -> q.sourceLineNo() >= 5)
                    .extracting(Question::prompt, Question::correctAnswer)
                    .containsExactlyInAnyOrder(
                            org.assertj.core.groups.Tuple.tuple("Plants make food through _____.", "Photosynthesis"),
                            org.assertj.core.groups.Tuple.tuple("_____ sits inside the chloroplasts.", "Chlorophyll"),
                            org.assertj.core.groups.Tuple.tuple("The _____ happens in the stroma.", "Calvin cycle"));
            assertThat(result.questions()).hasSize(6); // 3 definition blanks + 3 prose blanks
        }

        @Test
        void blankLinesAreNotReportedAndPlainLinesHaveNoStructure() {
            GenerationResult result = generator.generate(read("mixed.txt"), new Random(SEED), 50);

            assertThat(result.lineReport()).extracting(LineReport::lineNo).containsExactly(1, 2, 3, 5, 6, 7);
            assertThat(statusOf(result, 7)).isEqualTo(LineStatus.NO_STRUCTURE);
            assertThat(statusOf(result, 5)).isEqualTo(LineStatus.PRODUCED);
        }

        @Test
        void theLongestMatchingTermIsBlanked() {
            String notes = """
                    Cell: the basic unit of life
                    Cell membrane: the layer around a cell
                    The cell membrane controls what enters the cell.
                    """;
            GenerationResult result = generator.generate(notes, new Random(SEED), 50);

            assertThat(result.questions()).filteredOn(q -> q.sourceLineNo() == 3)
                    .singleElement()
                    .satisfies(q -> {
                        assertThat(q.prompt()).isEqualTo("The _____ controls what enters the cell.");
                        assertThat(q.correctAnswer()).isEqualTo("Cell membrane");
                    });
        }

        @Test
        void termsMatchWholeWordsOnly() {
            String notes = """
                    Cat: a small pet
                    Concatenate the two strings.
                    """;
            GenerationResult result = generator.generate(notes, new Random(SEED), 50);

            assertThat(statusOf(result, 2)).isEqualTo(LineStatus.NO_STRUCTURE);
        }

        @Test
        void pureProseProducesNoQuestions() {
            GenerationResult result = generator.generate(read("prose.txt"), new Random(SEED));

            assertThat(result.questions()).isEmpty();
            assertThat(result.lineReport()).hasSize(3)
                    .extracting(LineReport::status).containsOnly(LineStatus.NO_STRUCTURE);
        }
    }

    // ---------------------------------------------------------------- limits

    @Nested
    class Limits {

        @Test
        void linesOverFiveHundredCharactersAreSkipped() {
            String notes = "a".repeat(500) + "\n" + "b".repeat(501);

            GenerationResult result = generator.generate(notes, new Random(SEED));

            assertThat(statusOf(result, 1)).isEqualTo(LineStatus.NO_STRUCTURE);
            assertThat(statusOf(result, 2)).isEqualTo(LineStatus.LINE_TOO_LONG);
        }

        @Test
        void overLongBoldPhrasesAndTermsAreSkipped() {
            String notes = "The **" + "b".repeat(201) + "** is long.\n"
                    + "y".repeat(201) + ": a definition with an enormous one-word term";

            GenerationResult result = generator.generate(notes, new Random(SEED));

            assertThat(result.questions()).isEmpty();
            assertThat(statusOf(result, 1)).isEqualTo(LineStatus.TERM_TOO_LONG);
            assertThat(statusOf(result, 2)).isEqualTo(LineStatus.TERM_TOO_LONG);
        }

        @Test
        void varietyComesBeforeRepeatingATerm() {
            // mixed.txt has 6 candidate questions over 4 terms; a limit of 4 must use each term once.
            GenerationResult result = generator.generate(read("mixed.txt"), new Random(SEED), 4);

            assertThat(result.questions()).hasSize(4);
            assertThat(result.questions().stream().map(q -> q.term().toLowerCase()).distinct()).hasSize(4);
        }

        @Test
        void emptyNotesGiveAnEmptyResult() {
            GenerationResult result = generator.generate("  \n\n", new Random(SEED));

            assertThat(result.questions()).isEmpty();
            assertThat(result.lineReport()).isEmpty();
        }

        @Test
        void maxQuestionsMustBeAtLeastOne() {
            assertThatThrownBy(() -> generator.generate("Alpha: first", new Random(SEED), 0))
                    .isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        void theSameSeedGivesTheSameResult() {
            String notes = read("structured.txt");

            GenerationResult first = generator.generate(notes, new Random(7));
            GenerationResult second = generator.generate(notes, new Random(7));

            assertThat(first).isEqualTo(second);
        }
    }

    // ---------------------------------------------------------------- helpers

    private static String read(String sampleName) {
        try (InputStream in = QuestionGeneratorTest.class.getResourceAsStream("/notes/" + sampleName)) {
            if (in == null) {
                throw new IllegalStateException("Missing test sample notes/" + sampleName);
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    private static LineStatus statusOf(GenerationResult result, int lineNo) {
        return result.lineReport().stream()
                .filter(r -> r.lineNo() == lineNo)
                .map(LineReport::status)
                .findFirst()
                .orElseThrow(() -> new AssertionError("No line report for line " + lineNo));
    }

    private static long countStatus(GenerationResult result, LineStatus status) {
        Map<LineStatus, Long> counts = result.lineReport().stream()
                .collect(Collectors.groupingBy(LineReport::status, Collectors.counting()));
        return counts.getOrDefault(status, 0L);
    }
}
