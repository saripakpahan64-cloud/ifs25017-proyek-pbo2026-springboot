package org.delcom.ifs25017springbootkopicraft.domain.entity;

/** Ringkasan produksi untuk kartu dashboard. */
public record ProductionSummary(int totalBatches, long totalGreenWeightG, double avgWeightLossPercent,
                                double avgDtrPercent, int totalRecipes) {
}
