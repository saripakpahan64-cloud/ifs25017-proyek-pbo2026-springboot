package org.delcom.ifs25017springbootkopicraft.domain.entity;

import org.delcom.ifs25017springbootkopicraft.domain.exception.ValidationException;

public enum BrewMethod {
    V60("V60"), FRENCH_PRESS("French Press"), AEROPRESS("AeroPress"),
    ESPRESSO("Espresso"), MOKA_POT("Moka Pot");

    private final String label;

    BrewMethod(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    private static String normalize(String s) {
        return s.replaceAll("[^A-Za-z0-9]", "").toUpperCase();
    }

    /** Menerima nama enum atau label, tidak peka huruf besar/kecil dan spasi/underscore. */
    public static BrewMethod parse(String raw) {
        if (raw != null && !raw.isBlank()) {
            String key = normalize(raw);
            for (BrewMethod m : values()) {
                if (normalize(m.name()).equals(key) || normalize(m.label).equals(key)) {
                    return m;
                }
            }
        }
        throw new ValidationException("Metode seduh tidak dikenal: " + raw);
    }
}
