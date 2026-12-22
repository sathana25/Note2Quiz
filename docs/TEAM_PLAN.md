# Note2Quiz team plan

Who builds what, for the five of us. The design in [designs/note2quiz.md](designs/note2quiz.md)
is still the source of truth: the stack (Spring Boot + MySQL + React), no AI (questions are made by rules) and the
milestone order. That design was written for one builder. This file only splits its work among the team
so several parts can move at the same time.

## Who owns what

| Who | Owns | Milestones |
|---|---|---|
| **Sathana** (@sathana25) | Team lead, login and accounts (Spring Security), code review | 1, all |
| **Dhanya** (@buildwithdhanya) | Question generator and the quiz-generation endpoint | 0, 2 |
| **Sharvesh** (@Sharvesh-2008) | Database, note sets, quizzes and attempts API | 1, 2 |
| **Jegadhees** (@jegadhees-n07) | React frontend: core screens | 1, 2 |
| **Harixz** (@Harixz-01) | Progress dashboard, share by link, deployment | 3, 4, all |

These are first assignments. Swap them if someone is stronger at frontend or backend.

### Sathana: team lead, accounts and security
- Review and merge every pull request; keep `main` passing `mvnw test`.
- Spring Security, as in "Security wiring" in the design: JSON `POST /api/auth/register`, `/login`, `/logout`
  (204), `GET /api/auth/me` (204 when logged out), `GET /api/auth/csrf`, BCrypt, session auth, cookie CSRF,
  401 instead of redirects.
- Tests from the design: session ID rotates on login, register works with no prior session,
  login → logout → login works, POST without CSRF header returns 403.
- Keep the README status table up to date and lead the final demo.

**Done when:** a user can register, log in and log out from the React app, and the security tests pass.

### Dhanya: question generator
- Milestone 0 (already started): `QuestionGenerator` passing unit tests on 3 real note samples, with at least
  10 questions from the structured sample. **Due 2027-01-05.**
- Milestone 2: `QuizService` that runs the generator on a note set and saves the questions as a frozen snapshot;
  `POST /api/notesets/{id}/quizzes` returns 201 with `{quizId, questionCount, lineReport}`, or 422 with
  `{lineReport}` when no questions are produced.
- Reviews any pull request that touches `generator/`.

**Done when:** generating a quiz from saved notes works through the API, including the 422 case.

### Sharvesh: database and backend API
- Flyway migrations for every table in the design's data model (`users`, `note_sets`, `quizzes`, `questions`,
  `attempts`, `attempt_answers`) with `ON DELETE CASCADE`.
- JPA entities and repositories.
- Milestone 1: note set CRUD (`/api/notesets`), with the 50,000-character limit and Bean Validation (400 with a
  message per field).
- Milestone 2: `GET /api/quizzes/{id}` (no answers) and `POST /api/quizzes/{id}/attempts` (grade with
  `AnswerChecker`, save, return score and per-question review with the source line).
- Ownership checks everywhere: another user's IDs return 404. Integration test: user B cannot read user A's
  note set.

**Done when:** milestones 1 and 2 pass their integration tests against MySQL.

### Jegadhees: React frontend
- Set up `frontend/` (Vite + React + React Router) with the dev proxy from `/api` to `:8080`.
- One fetch wrapper: sends the `X-XSRF-TOKEN` header and follows the design's 401 rules.
- Screens: Login, Register, My Notes, Note editor (shows the line report: which lines made a question),
  Quiz (one question at a time), Results (score plus each wrong answer next to its source note line).
- Empty, error and "no questions found" states, with the "how to format your notes" example.

**Done when:** a logged-in user can paste notes, generate a quiz, take it and review mistakes in the browser.

### Harixz: dashboard, sharing and deployment
- Pick hosting (open question in the design) and deploy a first version early, then after every milestone.
- Maven build that bundles the React build into the JAR.
- Milestone 3: `GET /api/stats/me` (SQL `GROUP BY`) and the Dashboard screen with one chart.
- Milestone 4: share token (16 bytes from `SecureRandom`, base64url), `POST`/`DELETE /api/quizzes/{id}/share`,
  the public endpoints, and the `/q/:token` page that works logged out.
- Keep a test checklist and run it on the live site before each milestone is marked done.

**Done when:** the public URL passes the design's success criteria end to end.

## Order of work

Milestones still finish in order and each ends with a deploy. People start the next part early against
fake data, so nobody waits.

| Phase | Finishes | Meanwhile |
|---|---|---|
| Now → 2027-01-05 | **Milestone 0**: generator (Dhanya) | Sathana: security skeleton. Sharvesh: Flyway schema. Jegadhees: frontend skeleton and login screens. Harixz: hosting chosen, empty app deployed. |
| Next | **Milestone 1**: accounts and saved notes | Dhanya: `QuizService`. Jegadhees: quiz screens with sample data. |
| Then | **Milestone 2**: take a quiz, score, review | Harixz: stats query and share token. |
| Last | **Milestones 3 and 4**: dashboard and share by link | Everyone: testing, README screenshots, demo. |

Target dates after milestone 0: set them together at the next team meeting.

## Shared shapes

These come from the code and the design. Change them only in a pull request the whole team can see.

A question as the API returns it (from `generator/Question.java`; `correctAnswer` is left out until the quiz is
submitted):

```json
{
  "type": "MCQ",
  "prompt": "What is Encapsulation?",
  "options": ["Bundling data with methods", "...", "...", "..."],
  "sourceLineNo": 3,
  "sourceText": "Encapsulation: bundling data with methods",
  "term": "Encapsulation"
}
```

Line statuses (from `generator/LineStatus.java`): `PRODUCED`, `NOT_SELECTED`, `NO_STRUCTURE`, `LINE_TOO_LONG`,
`DUPLICATE`, `TERM_TOO_LONG`.

## Team rules

- **One branch per task.** Open a pull request to `main`; Sathana reviews and merges. Changes to `generator/`
  also need Dhanya's review.
- **Tests pass first.** Run `mvnw.cmd test` (Windows) or `./mvnw test` before opening a pull request.
- **Design changes go through the design doc.** If the plan needs to change, edit
  `docs/designs/note2quiz.md` in a pull request, so the doc stays true.
- **Daily check-in** in the group chat: what I did, what's next, what I'm stuck on.
- **AI tools:** this repo requires gstack for AI-assisted work (see `CLAUDE.md`).

## After v1 (optional)

- **Quiz battles:** friends join a shared quiz with a room code and race on a live leaderboard. It builds on
  milestone 4's share links.
- Live "line → question" preview in the note editor (already a stretch goal in the design).
