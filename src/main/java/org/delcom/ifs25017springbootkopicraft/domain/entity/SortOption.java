package org.delcom.ifs25017springbootkopicraft.domain.entity;

import java.util.Comparator;
import java.util.List;

/** Opsi urutan untuk batch roasting dan resep seduh. */
public enum SortOption {
    NEWEST_FIRST("Terbaru di atas"),
    OLDEST_FIRST("Terlama di atas"),
    NAME_ASC("Nama biji A-Z"),
    WEIGHT_LOSS_DESC("Weight loss tertinggi"),
    METHOD_ASC("Metode A-Z"),
    BREW_TIME_DESC("Waktu seduh terlama");

    private final String label;

    SortOption(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    public static List<SortOption> batchOptions() {
        return List.of(NEWEST_FIRST, OLDEST_FIRST, NAME_ASC, WEIGHT_LOSS_DESC);
    }

    public static List<SortOption> recipeOptions() {
        return List.of(NEWEST_FIRST, OLDEST_FIRST, METHOD_ASC, BREW_TIME_DESC);
    }

    public Comparator<RoastBatch> batchComparator() {
        Comparator<RoastBatch> newest = Comparator.comparing(RoastBatch::getCreatedAt)
                .thenComparing(RoastBatch::getId).reversed();
        return switch (this) {
            case OLDEST_FIRST -> Comparator.comparing(RoastBatch::getCreatedAt)
                    .thenComparing(RoastBatch::getId);
            case NAME_ASC -> Comparator.comparing((RoastBatch b) -> b.getBeanName().toLowerCase())
                    .thenComparing(RoastBatch::getId);
            case WEIGHT_LOSS_DESC -> Comparator.comparingDouble(RoastBatch::weightLossPercent)
                    .reversed().thenComparing(RoastBatch::getId);
            default -> newest;
        };
    }

    public Comparator<BrewRecipe> recipeComparator() {
        Comparator<BrewRecipe> newest = Comparator.comparing(BrewRecipe::getCreatedAt)
                .thenComparing(BrewRecipe::getId).reversed();
        return switch (this) {
            case OLDEST_FIRST -> Comparator.comparing(BrewRecipe::getCreatedAt)
                    .thenComparing(BrewRecipe::getId);
            case METHOD_ASC -> Comparator.comparing((BrewRecipe r) -> r.getMethod().label().toLowerCase())
                    .thenComparing(BrewRecipe::getId);
            case BREW_TIME_DESC -> Comparator.comparingInt(BrewRecipe::getBrewSec)
                    .reversed().thenComparing(BrewRecipe::getId);
            default -> newest;
        };
    }
}
