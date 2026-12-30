package com.sportradar.scoreboard;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ScoreTest {

    @ParameterizedTest
    @CsvSource({"-1, 0", "0, -1"})
    void rejectsNegativeGoals(int home, int away) {
        assertThrows(IllegalArgumentException.class, () -> new Score(home, away));
    }

    @Test
    void totalIsTheSumOfBothTeamsGoals() {
        assertEquals(12, new Score(10, 2).total());
    }

    @Test
    void totalDoesNotOverflow() {
        assertEquals(2_147_483_648L, new Score(Integer.MAX_VALUE, 1).total());
    }
}
