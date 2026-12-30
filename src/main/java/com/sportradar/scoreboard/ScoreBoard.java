package com.sportradar.scoreboard;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.SequencedMap;

/**
 * The football matches currently in progress.
 *
 * <p>A match is identified by its home and away team, as a team plays at most one match at a time.
 * This class is thread-safe, and everything it returns is immutable.
 */
public final class ScoreBoard {

    private static final Comparator<Match> HIGHEST_TOTAL_FIRST =
            Comparator.comparingLong(Match::totalScore).reversed();

    /** Matches in progress, in the order they were started. Replacing a match keeps its position. */
    private final SequencedMap<Fixture, Match> matches = new LinkedHashMap<>();

    /**
     * Starts a match with the score 0 - 0.
     *
     * @throws IllegalArgumentException if both teams are the same
     * @throws IllegalStateException    if either team is already playing
     */
    public synchronized void startMatch(Team home, Team away) {
        Match match = Match.start(home, away);
        requireNotPlaying(home);
        requireNotPlaying(away);
        matches.put(new Fixture(home, away), match);
    }

    /**
     * Replaces the score of a match. The new score may be lower, for example after a disallowed goal.
     *
     * @throws NoSuchElementException if the match is not in progress
     */
    public synchronized Match updateScore(Team home, Team away, Score score) {
        Match updated = matchInProgress(home, away).withScore(score);
        matches.put(new Fixture(home, away), updated);
        return updated;
    }

    /**
     * Removes a match from the scoreboard.
     *
     * @return the match with its final score
     * @throws NoSuchElementException if the match is not in progress
     */
    public synchronized Match finishMatch(Team home, Team away) {
        Match finished = matchInProgress(home, away);
        matches.remove(new Fixture(home, away));
        return finished;
    }

    /**
     * Returns the matches in progress, highest total score first. Matches with the same total are
     * ordered by the most recently started first.
     */
    public synchronized List<Match> summary() {
        // The sort is stable, so ties keep the most-recent-first order of the reversed map.
        return matches.reversed().values().stream().sorted(HIGHEST_TOTAL_FIRST).toList();
    }

    /**
     * Returns every score a match in progress has had, oldest first. It starts with 0 - 0, ends with
     * the current score and includes corrections. Repeating the current score adds no entry.
     *
     * @throws NoSuchElementException if the match is not in progress
     */
    public synchronized List<Score> scoreHistory(Team home, Team away) {
        return matchInProgress(home, away).scoreHistory();
    }

    private void requireNotPlaying(Team team) {
        if (matches.values().stream().anyMatch(match -> match.involves(team))) {
            throw new IllegalStateException(team + " is already playing");
        }
    }

    private Match matchInProgress(Team home, Team away) {
        Match match = matches.get(new Fixture(home, away));
        if (match == null) {
            throw new NoSuchElementException("No match in progress: " + home + " - " + away);
        }
        return match;
    }

    private record Fixture(Team home, Team away) {

        private Fixture {
            Objects.requireNonNull(home, "home team");
            Objects.requireNonNull(away, "away team");
        }
    }
}
