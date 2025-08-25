package com.cs2a.pms.domain;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum Severity {
    CRITICAL_1(1, "Critical"),
    CRITICAL_2(2, "Critical"),
    MODERATE_3(3, "Moderate"),
    MODERATE_4(4, "Moderate"),
    MINOR_5(5, "Minor");

    private final int level;
    private final String label;

    Severity(int level, String label) {
        this.level = level;
        this.label = label;
    }

    /** Lower number = higher priority. */
    @JsonValue
    public int getLevel() { return level; }

    public String getLabel() { return label; }

    public boolean isCritical() { return level <= 2; }

    /** O(1) mapping for API inputs; throws on invalid levels. */
    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static Severity fromLevel(int level) {
        return switch (level) {
            case 1 -> CRITICAL_1;
            case 2 -> CRITICAL_2;
            case 3 -> MODERATE_3;
            case 4 -> MODERATE_4;
            case 5 -> MINOR_5;
            default -> throw new IllegalArgumentException("Invalid severity level: " + level);
        };
    }
}
