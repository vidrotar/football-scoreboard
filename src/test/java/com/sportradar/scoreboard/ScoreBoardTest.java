package com.sportradar.scoreboard;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.Test;

class ScoreBoardTest {

    private static final Team MEXICO = new Team("Mexico");
    private static final Team CANADA = new Team("Canada");
    private static final Team SPAIN = new Team("Spain");
    private static final Team BRAZIL = new Team("Brazil");
    private static final Team GERMANY = new Team("Germany");
    private static final Team FRANCE = new Team("France");
    private static final Team URUGUAY = new Team("Uruguay");
    private static final Team ITALY = new Team("Italy");
    private static final Team ARGENTINA = new Team("Argentina");
    private static final Team AUSTRALIA = new Team("Australia");

    private final ScoreBoard scoreBoard = new ScoreBoard();

    @Test
    void newScoreBoardIsEmpty() {
        assertSummary();
    }

    @Test
    void startedMatchAppearsAtNilNil() {
        scoreBoard.startMatch(MEXICO, CANADA);

        assertSummary("Mexico 0 - Canada 0");
    }

    @Test
    void rejectsMatchWhenEitherTeamIsAlreadyPlaying() {
        scoreBoard.startMatch(MEXICO, CANADA);

        assertThrows(IllegalStateException.class, () -> scoreBoard.startMatch(MEXICO, CANADA));
        assertThrows(IllegalStateException.class, () -> scoreBoard.startMatch(CANADA, MEXICO));
        assertThrows(IllegalStateException.class, () -> scoreBoard.startMatch(MEXICO, SPAIN));
        assertThrows(IllegalStateException.class, () -> scoreBoard.startMatch(SPAIN, CANADA));
        assertSummary("Mexico 0 - Canada 0");
    }

    @Test
    void updatesOnlyTheGivenMatch() {
        scoreBoard.startMatch(MEXICO, CANADA);
        scoreBoard.startMatch(SPAIN, BRAZIL);

        Match updated = scoreBoard.updateScore(MEXICO, CANADA, new Score(0, 5));

        assertEquals("Mexico 0 - Canada 5", updated.toString());
        assertSummary("Mexico 0 - Canada 5", "Spain 0 - Brazil 0");
    }

    @Test
    void scoreCanBeCorrectedDownwards() {
        scoreBoard.startMatch(MEXICO, CANADA);
        scoreBoard.updateScore(MEXICO, CANADA, new Score(1, 0));

        scoreBoard.updateScore(MEXICO, CANADA, new Score(0, 0));

        assertSummary("Mexico 0 - Canada 0");
    }

    @Test
    void finishedMatchIsReturnedAndRemoved() {
        scoreBoard.startMatch(MEXICO, CANADA);
        scoreBoard.startMatch(SPAIN, BRAZIL);
        scoreBoard.updateScore(MEXICO, CANADA, new Score(0, 5));

        Match finished = scoreBoard.finishMatch(MEXICO, CANADA);

        assertEquals("Mexico 0 - Canada 5", finished.toString());
        assertSummary("Spain 0 - Brazil 0");
    }

    @Test
    void teamsCanPlayAgainAfterFinishing() {
        scoreBoard.startMatch(MEXICO, CANADA);
        scoreBoard.updateScore(MEXICO, CANADA, new Score(0, 5));
        scoreBoard.finishMatch(MEXICO, CANADA);

        scoreBoard.startMatch(MEXICO, CANADA);

        assertSummary("Mexico 0 - Canada 0");
    }

    @Test
    void rejectsChangesToMatchNotInProgress() {
        scoreBoard.startMatch(MEXICO, CANADA);
        scoreBoard.startMatch(SPAIN, BRAZIL);
        scoreBoard.finishMatch(SPAIN, BRAZIL);

        assertThrows(NoSuchElementException.class,
                () -> scoreBoard.updateScore(SPAIN, BRAZIL, new Score(1, 0)));
        assertThrows(NoSuchElementException.class, () -> scoreBoard.finishMatch(SPAIN, BRAZIL));
        assertThrows(NoSuchElementException.class, () -> scoreBoard.finishMatch(CANADA, MEXICO));
        assertSummary("Mexico 0 - Canada 0");
    }

    @Test
    void rejectsMissingTeam() {
        assertThrows(NullPointerException.class, () -> scoreBoard.startMatch(null, CANADA));
        assertThrows(NullPointerException.class,
                () -> scoreBoard.updateScore(MEXICO, null, new Score(1, 0)));
        assertThrows(NullPointerException.class, () -> scoreBoard.finishMatch(null, CANADA));
    }

    @Test
    void summaryIsOrderedByTotalScoreThenMostRecentlyStarted() {
        scoreBoard.startMatch(MEXICO, CANADA);
        scoreBoard.startMatch(SPAIN, BRAZIL);
        scoreBoard.startMatch(GERMANY, FRANCE);
        scoreBoard.startMatch(URUGUAY, ITALY);
        scoreBoard.startMatch(ARGENTINA, AUSTRALIA);
        scoreBoard.updateScore(MEXICO, CANADA, new Score(0, 5));
        scoreBoard.updateScore(SPAIN, BRAZIL, new Score(10, 2));
        scoreBoard.updateScore(GERMANY, FRANCE, new Score(2, 2));
        scoreBoard.updateScore(URUGUAY, ITALY, new Score(6, 6));
        scoreBoard.updateScore(ARGENTINA, AUSTRALIA, new Score(3, 1));

        assertSummary(
                "Uruguay 6 - Italy 6",
                "Spain 10 - Brazil 2",
                "Mexico 0 - Canada 5",
                "Argentina 3 - Australia 1",
                "Germany 2 - France 2");
    }

    @Test
    void tiesDependOnStartOrderNotUpdateOrder() {
        scoreBoard.startMatch(MEXICO, CANADA);
        scoreBoard.startMatch(SPAIN, BRAZIL);
        scoreBoard.updateScore(SPAIN, BRAZIL, new Score(1, 0));
        scoreBoard.updateScore(MEXICO, CANADA, new Score(0, 1));

        assertSummary("Spain 1 - Brazil 0", "Mexico 0 - Canada 1");
    }

    @Test
    void summaryIsAnUnmodifiableSnapshot() {
        scoreBoard.startMatch(MEXICO, CANADA);
        List<Match> before = scoreBoard.summary();

        scoreBoard.updateScore(MEXICO, CANADA, new Score(0, 5));

        assertEquals("Mexico 0 - Canada 0", before.getFirst().toString());
        assertThrows(UnsupportedOperationException.class, before::clear);
    }

    @Test
    void scoreHistoryCoversOnlyTheGivenMatch() {
        scoreBoard.startMatch(MEXICO, CANADA);
        scoreBoard.startMatch(SPAIN, BRAZIL);
        scoreBoard.updateScore(MEXICO, CANADA, new Score(0, 1));
        scoreBoard.updateScore(SPAIN, BRAZIL, new Score(1, 0));
        scoreBoard.updateScore(MEXICO, CANADA, new Score(0, 2));

        assertEquals(
                List.of(new Score(0, 0), new Score(0, 1), new Score(0, 2)),
                scoreBoard.scoreHistory(MEXICO, CANADA));
    }

    @Test
    void scoreHistoryIsAnUnmodifiableSnapshot() {
        scoreBoard.startMatch(MEXICO, CANADA);
        List<Score> before = scoreBoard.scoreHistory(MEXICO, CANADA);

        scoreBoard.updateScore(MEXICO, CANADA, new Score(0, 1));

        assertEquals(List.of(new Score(0, 0)), before);
        assertThrows(UnsupportedOperationException.class, before::clear);
    }

    @Test
    void scoreHistoryIsOnlyAvailableWhileInProgress() {
        scoreBoard.startMatch(MEXICO, CANADA);
        scoreBoard.finishMatch(MEXICO, CANADA);

        assertThrows(NoSuchElementException.class, () -> scoreBoard.scoreHistory(MEXICO, CANADA));
    }

    @Test
    void rematchStartsWithANewScoreHistory() {
        scoreBoard.startMatch(MEXICO, CANADA);
        scoreBoard.updateScore(MEXICO, CANADA, new Score(0, 1));
        scoreBoard.finishMatch(MEXICO, CANADA);

        scoreBoard.startMatch(MEXICO, CANADA);

        assertEquals(List.of(new Score(0, 0)), scoreBoard.scoreHistory(MEXICO, CANADA));
    }

    private void assertSummary(String... expected) {
        assertEquals(List.of(expected), scoreBoard.summary().stream().map(Match::toString).toList());
    }
}
