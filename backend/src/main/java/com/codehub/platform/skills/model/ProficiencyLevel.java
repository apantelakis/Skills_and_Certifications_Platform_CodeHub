package com.codehub.platform.skills.model;

/**
 * Common proficiency scale for all skills (Glossary 2.7.2).
 * Default 4-level scale until Code.Hub confirms the skills framework (open decision OD-2).
 */
public enum ProficiencyLevel {
    BEGINNER(1),
    INTERMEDIATE(2),
    ADVANCED(3),
    EXPERT(4);

    private final int rank;

    ProficiencyLevel(int rank) {
        this.rank = rank;
    }

    /** Numeric position on the scale, used for "at least" filters in the Admin Overview (UC-10). */
    public int rank() {
        return rank;
    }

    public boolean isAtLeast(ProficiencyLevel other) {
        return rank >= other.rank;
    }
}
