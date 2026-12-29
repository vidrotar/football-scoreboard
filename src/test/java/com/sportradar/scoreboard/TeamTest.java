package com.sportradar.scoreboard;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

class TeamTest {

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "   "})
    void rejectsMissingName(String name) {
        assertThrows(IllegalArgumentException.class, () -> new Team(name));
    }

    @Test
    void ignoresSurroundingWhitespace() {
        assertEquals(new Team("Mexico"), new Team("  Mexico "));
    }
}
