# Note2Quiz

Paste your study notes, get a quiz. No AI: the structure you already write in your notes
(`Term: definition` lines, bullets, **bold** key words) is the question bank.

Stack: Spring Boot 4 (Java 17) + MySQL + React. Full design: [docs/designs/note2quiz.md](docs/designs/note2quiz.md).
Who builds what: [docs/TEAM_PLAN.md](docs/TEAM_PLAN.md).

## Status

| Milestone | What | Status |
|---|---|---|
| 0 | Rule-based question generator + unit tests | in progress |
| 1 | Accounts + saved notes | not started |
| 2 | Take quiz + score + review | not started |
| 3 | Progress dashboard | not started |
| 4 | Share quiz by link | not started |

## How the generator works

See the class comment in `src/main/java/com/note2quiz/generator/QuestionGenerator.java`.
In short:

- `Term: definition`, `Term - definition` and `Term — definition` lines are definitions.
- With 4 or more distinct definitions, each one can become a multiple-choice question
  ("What is X?" or "Which term means: ..."). The wrong options are the other definitions from
  the same notes.
- With fewer, each definition becomes a fill-in-the-blank question.
- Other sentences that mention a defined term or a **bold** phrase become fill-in-the-blank questions.
- Every non-blank line gets a status (produced, not selected, no structure, too long, duplicate),
  so the app can show which lines worked.

Known limitations (v1): abbreviations such as "e.g." split sentences; a hyphen in ordinary prose can
look like `Term - definition`; typed answers must match exactly apart from case, spacing and
surrounding punctuation (plurals and typos count as wrong).

## Running the tests

Needs JDK 17 or newer. From the project folder on Windows:

```
mvnw.cmd test
```

or open the project in IntelliJ and run the tests in `src/test/java`.
