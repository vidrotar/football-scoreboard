package com.sportradar.scoreboard;

/**
 * A football team, identified by its name. Names are trimmed and case-sensitive.
 */
public record Team(String name) {

    /**
     * @throws IllegalArgumentException if the name is null or blank
     */
    public Team {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Team name must not be blank");
        }
        name = name.strip();
    }

    @Override
    public String toString() {
        return name;
    }
}
