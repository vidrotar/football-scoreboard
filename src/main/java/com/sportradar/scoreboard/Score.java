package com.sportradar.scoreboard;

/**
 * The goals of the home and the away team at one point in a match.
 */
public record Score(int home, int away) {

    /** The score every match starts with. */
    public static final Score NIL_NIL = new Score(0, 0);

    /**
     * @throws IllegalArgumentException if either number of goals is negative
     */
    public Score {
        if (home < 0 || away < 0) {
            throw new IllegalArgumentException("Goals must not be negative: " + home + " - " + away);
        }
    }

    public long total() {
        return (long) home + away;
    }

    @Override
    public String toString() {
        return home + " - " + away;
    }
}
