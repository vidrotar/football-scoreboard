package com.sportradar.scoreboard;

import java.util.Objects;

/**
 * An immutable snapshot of a match between two different teams.
 *
 * <p>Matches are started and updated through a {@link ScoreBoard}.
 */
public final class Match {

    private final Team home;
    private final Team away;
    private final Score score;

    private Match(Team home, Team away, Score score) {
        this.home = home;
        this.away = away;
        this.score = score;
    }

    static Match start(Team home, Team away) {
        Objects.requireNonNull(home, "home team");
        Objects.requireNonNull(away, "away team");
        if (home.equals(away)) {
            throw new IllegalArgumentException("A team cannot play against itself: " + home);
        }
        return new Match(home, away, Score.NIL_NIL);
    }

    Match withScore(Score newScore) {
        Objects.requireNonNull(newScore, "score");
        return new Match(home, away, newScore);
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
        return score;
    }

    public long totalScore() {
        return score.total();
    }

    @Override
    public String toString() {
        return home + " " + score.home() + " - " + away + " " + score.away();
    }
}
