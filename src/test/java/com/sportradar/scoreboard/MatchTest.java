package com.sportradar.scoreboard;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class MatchTest {

    private static final Team MEXICO = new Team("Mexico");
    private static final Team CANADA = new Team("Canada");
    private static final Team SPAIN = new Team("Spain");

    private final Match match = Match.start(MEXICO, CANADA);

    @Test
    void startsAtNilNil() {
        assertEquals(MEXICO, match.home());
        assertEquals(CANADA, match.away());
        assertEquals(new Score(0, 0), match.score());
    }

    @Test
    void rejectsTeamPlayingAgainstItself() {
        assertThrows(IllegalArgumentException.class, () -> Match.start(MEXICO, new Team("Mexico")));
    }

    @Test
    void rejectsMissingValues() {
        assertThrows(NullPointerException.class, () -> Match.start(null, CANADA));
        assertThrows(NullPointerException.class, () -> Match.start(MEXICO, null));
        assertThrows(NullPointerException.class, () -> match.withScore(null));
    }

    @Test
    void newScoreLeavesTheOriginalMatchUnchanged() {
        Match updated = match.withScore(new Score(0, 5));

        assertEquals(new Score(0, 5), updated.score());
        assertEquals(5, updated.totalScore());
        assertEquals(Score.NIL_NIL, match.score());
    }

    @Test
    void remembersEveryScoreOldestFirst() {
        Match updated = match
                .withScore(new Score(1, 0))
                .withScore(new Score(1, 1))
                .withScore(new Score(1, 0));

        assertEquals(
                List.of(new Score(0, 0), new Score(1, 0), new Score(1, 1), new Score(1, 0)),
                updated.scoreHistory());
        assertEquals(List.of(new Score(0, 0)), match.scoreHistory());
    }

    @Test
    void repeatedScoreIsNotANewHistoryEntry() {
        Match updated = match.withScore(new Score(1, 0)).withScore(new Score(1, 0));

        assertEquals(List.of(new Score(0, 0), new Score(1, 0)), updated.scoreHistory());
    }

    @Test
    void involvesOnlyItsOwnTeams() {
        assertTrue(match.involves(MEXICO));
        assertTrue(match.involves(CANADA));
        assertFalse(match.involves(SPAIN));
    }

    @Test
    void readsAsAScoreboardLine() {
        assertEquals("Mexico 0 - Canada 5", match.withScore(new Score(0, 5)).toString());
    }
}
