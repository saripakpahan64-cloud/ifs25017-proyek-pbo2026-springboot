package org.delcom.ifs25017springbootkopicraft.domain.entity;

public enum RoastLevelFilter {
    ALL("Semua level", null), LIGHT("Light", RoastLevel.LIGHT),
    MEDIUM("Medium", RoastLevel.MEDIUM), DARK("Dark", RoastLevel.DARK);

    private final String label;
    private final RoastLevel level;

    RoastLevelFilter(String label, RoastLevel level) {
        this.label = label;
        this.level = level;
    }

    public String label() {
        return label;
    }

    public boolean matches(RoastLevel candidate) {
        return level == null || level == candidate;
    }
}
