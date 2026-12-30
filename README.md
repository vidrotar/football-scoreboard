# Live Football World Cup Scoreboard

A small Java library that tracks football matches in progress and their scores. It has no runtime dependencies.

## Usage

```java
ScoreBoard scoreBoard = new ScoreBoard();
Team mexico = new Team("Mexico");
Team canada = new Team("Canada");

scoreBoard.startMatch(mexico, canada);                      // Mexico 0 - Canada 0
scoreBoard.updateScore(mexico, canada, new Score(0, 5));    // Mexico 0 - Canada 5
List<Match> live = scoreBoard.summary();
List<Score> history = scoreBoard.scoreHistory(mexico, canada);    // [0 - 0, 0 - 5]
Match finished = scoreBoard.finishMatch(mexico, canada);    // removed, returned with its final score
```

`summary()` lists the highest total score first. Matches with the same total are ordered by the most recently started
first.

## Additional feature: score history

`scoreHistory(home, away)` returns every score a match in progress has had, oldest first.

**Why this feature:** the summary only shows the current score. Consumers of live data often also need to know how the
match got there: to draw a timeline, to detect a comeback, or to catch up on updates they missed. The scoreboard already
sees every update, so it can offer this without asking more of the caller.

**How it behaves:**

- It starts with 0 - 0 and ends with the current score.
- Corrections are kept: 1 - 0 followed by 0 - 0 shows both.
- Sending the current score again adds no entry, as nothing changed.
- It contains the scores as reported. An update from 0 - 0 to 0 - 5 is one entry, not five goals.
- It is only available while the match is in progress. After that the call fails like any other for an unknown match.

**Trade-off:** each update copies the match's history to keep `Match` immutable. A football match has few score changes,
so the simplicity is worth it. Entries have no time or scorer, as the scoreboard is not given that information.

## Build

Requires Java 25 and Maven 3.10.3 or later within 3.x. The build checks both.

```shell
mvn verify
```

Without a local installation, Docker is enough:

```shell
docker run --rm -v "$PWD":/app -w /app maven:3.10.3-eclipse-temurin-25 mvn verify
```

On Linux, the container leaves a `target/` folder owned by root.

## Design

| Type | Responsibility |
|---|---|
| `Team` | Has a valid name |
| `Score` | Has no negative goals, knows its total |
| `Match` | Is between two different teams, starts at 0 - 0, knows its score and score history |
| `ScoreBoard` | Knows which matches are in progress, that a team plays only one at a time, and their order |

Each type protects its own rules, so an invalid `Team`, `Score` or `Match` cannot exist. `Match` can only be created
through the scoreboard.

## Assumptions

- A team plays at most one match at a time. Starting a match with a team that is already playing is rejected.
- Home and away matter: Mexico - Canada is not Canada - Mexico.
- An update carries the complete new score, not a single goal. The score may go down, as goals can be disallowed.
- A finished match leaves the scoreboard. The library does not keep it.
- Team names are trimmed but case-sensitive. Mapping "mexico" or "MEX" to one team is up to the caller.

## Reasoning and trade-offs

- **Teams identify a match, not a generated id.** Since a team plays only one match at a time, the pair is unique and
  callers have no id to store. A board that needed the same pairing twice at once would need ids.
- **Start order instead of timestamps.** Matches are kept in the order they were started. This makes "most recently
  started" exact, with no clock to inject and no equal timestamps.
- **A `SequencedMap` keyed by home and away team.** The `LinkedHashMap` finds a match in constant time and keeps the
  start order, also when a score is replaced. Starting a match still checks every live match for a busy team, and the
  summary is sorted when requested. With few matches live at once, a second index or a permanently sorted structure
  would add complexity without a noticeable gain.
- **Immutable matches.** An update replaces the `Match`, so a summary a consumer holds never changes under them. The
  cost is one small object per update.
- **Synchronized methods.** Live updates may come from several threads. One lock is easy to reason about, and the
  operations are short. Heavy contention would call for something finer.
- **Standard exceptions.** `IllegalArgumentException` for invalid values, including a missing team name,
  `IllegalStateException` when a team is already playing, `NoSuchElementException` when a match is not in progress and
  `NullPointerException` when a `Team` or `Score` argument is null. Custom exceptions would add types without adding information.
- **In memory only.** Persistence, events and a REST API are outside the scope of a simple library.

## Continuous integration

[The CI workflow](.github/workflows/ci.yml) runs the tests on every push and pull request. A ruleset on `main` requires
the `test` check, so a pull request with failing tests cannot be merged.
