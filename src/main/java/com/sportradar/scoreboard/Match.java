package com.sportradar.scoreboard;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * An immutable snapshot of a match between two different teams.
 *
 * <p>Matches are started and updated through a {@link ScoreBoard}.
 */
public final class Match {

    private final Team home;
    private final Team away;
    /** Every score so far, oldest first. Never empty: the last one is the current score. */
    private final List<Score> scoreHistory;

    private Match(Team home, Team away, List<Score> scoreHistory) {
        this.home = home;
        this.away = away;
        this.scoreHistory = List.copyOf(scoreHistory);
    }

    static Match start(Team home, Team away) {
        Objects.requireNonNull(home, "home team");
        Objects.requireNonNull(away, "away team");
        if (home.equals(away)) {
            throw new IllegalArgumentException("A team cannot play against itself: " + home);
        }
        return new Match(home, away, List.of(Score.NIL_NIL));
    }

    Match withScore(Score newScore) {
        Objects.requireNonNull(newScore, "score");
        if (newScore.equals(score())) {
            return this;
        }
        List<Score> extended = new ArrayList<>(scoreHistory);
        extended.add(newScore);
        return new Match(home, away, extended);
    }

    List<Score> scoreHistory() {
        return scoreHistory;
    }

    boolean involves(Team team) {
        return home.equals(team) || away.equals(team);
    }

    public Team home() {
        return home;
    }

    public Team away() {
        return away;
    }

    public Score score() {
        return scoreHistory.getLast();
    }

    public long totalScore() {
        return score().total();
    }

    @Override
    public String toString() {
        return home + " " + score().home() + " - " + away + " " + score().away();
    }
}
