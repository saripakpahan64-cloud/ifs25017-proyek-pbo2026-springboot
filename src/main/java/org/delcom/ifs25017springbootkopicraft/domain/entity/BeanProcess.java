package org.delcom.ifs25017springbootkopicraft.domain.entity;

import org.delcom.ifs25017springbootkopicraft.domain.exception.ValidationException;

public enum BeanProcess {
    WASHED("Washed"), NATURAL("Natural"), HONEY("Honey");

    private final String label;

    BeanProcess(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    public static BeanProcess parse(String raw) {
        if (raw != null) {
            String key = raw.trim();
            for (BeanProcess p : values()) {
                if (p.name().equalsIgnoreCase(key) || p.label.equalsIgnoreCase(key)) {
                    return p;
                }
            }
        }
        throw new ValidationException("Proses biji tidak dikenal: " + raw);
    }
}
