package org.delcom.ifs25017springbootkopicraft.domain.entity;

public enum BrewMethodFilter {
    ALL("Semua metode", null),
    V60("V60", BrewMethod.V60),
    FRENCH_PRESS("French Press", BrewMethod.FRENCH_PRESS),
    AEROPRESS("AeroPress", BrewMethod.AEROPRESS),
    ESPRESSO("Espresso", BrewMethod.ESPRESSO),
    MOKA_POT("Moka Pot", BrewMethod.MOKA_POT);

    private final String label;
    private final BrewMethod method;

    BrewMethodFilter(String label, BrewMethod method) {
        this.label = label;
        this.method = method;
    }

    public String label() {
        return label;
    }

    public boolean matches(BrewMethod candidate) {
        return method == null || method == candidate;
    }
}
