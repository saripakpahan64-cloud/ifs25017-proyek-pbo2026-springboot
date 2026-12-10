package org.delcom.ifs25017springbootkopicraft.domain.entity;

import org.delcom.ifs25017springbootkopicraft.domain.exception.ValidationException;

public enum RoastLevel {
    LIGHT("Light"), MEDIUM("Medium"), DARK("Dark");

    private final String label;

    RoastLevel(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    public static RoastLevel parse(String raw) {
        if (raw != null) {
            String key = raw.trim();
            for (RoastLevel l : values()) {
                if (l.name().equalsIgnoreCase(key) || l.label.equalsIgnoreCase(key)) {
                    return l;
                }
            }
        }
        throw new ValidationException("Level roasting tidak dikenal: " + raw);
    }
}
