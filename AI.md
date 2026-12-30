# AI usage

## Summary

The solution was built with [Claude Code](https://claude.com/claude-code) (Claude Opus 5.6).

- **The author** set the goals and constraints: Java and Maven versions, KISS and clean code, domain objects that own
  their logic, the score history feature and the merge-blocking CI. The author also reviewed and approved the plan
  before any code was written.
- **The AI** read the exercise, proposed the design, and wrote the code, tests, workflow and documentation.

## Prompt history

### 1. Task

> read the document for the task of "ODDS and Data - JAVA Coding Task" and implement is as a senior java engineer. The
> library should be simple, lighweight. Use the latest java LTS version 25 and comptabile maven version (3.10.3). Use
> clean coding principles, kiss and set each domain object to be responsible for it's own logic. Write unit tests which
> will cover core domain logic. For the additional feature implement the score history. For a match in progress, it
> returns every score the match has had, oldest first. This is a good functionality for the consumers of the library to
> get the past scores of each match. You will publish the code in my repo for which I will provide you the access token.
> Create also a workflow which will run test on each commit/merge request. In case the tests would fail, the merge
> request should be blocked until the tests are fixed.

### 2. Clarifying questions from the AI

| Question | Answer |
|---|---|
| Where should this be published? | A new GitHub repository |
| Public or private repository? | Public, so that GitHub can enforce the required check |
| Which commit author identity? | GitHub noreply address |

### 3. Plan approval

The AI presented a plan and the author approved it without changes.

### 4. Review of the implementation

> as the startMatch return value is not used anywhere, make it void

> we should instead of using indexOf, use another data type that would speed up the process of fetching the matches,
> e.g. sequencedMap

> now do an independent code review. Check also for unnecessary comments.

A separate AI agent reviewed the library. The confirmed findings were fixed in a commit of their own.

## Artifacts that guided the implementation

- The exercise document (not included, as it belongs to Sportradar). Its example scenario is a test in
  `ScoreBoardTest`.
- The approved plan. Its main decisions:
  - Four types: `Team`, `Score`, `Match` and `ScoreBoard`, each enforcing its own rules
  - A match is identified by its home and away teams, without ids
  - Ordering relies on start order and a stable sort, without a clock
  - Scores are absolute and can be corrected downwards
  - Immutable results and synchronized operations
  - The score history arrives in a commit of its own, through a pull request

## Verification

The build ran in the same Maven 3.10.3 and Java 25 image that CI uses, separately for each commit. The ordering logic
was also broken on purpose to confirm that the tests catch it.
