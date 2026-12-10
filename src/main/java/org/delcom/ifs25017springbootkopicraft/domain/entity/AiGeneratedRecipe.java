package org.delcom.ifs25017springbootkopicraft.domain.entity;

/** Hasil mentah AI untuk resep seduh (belum disimpan). */
public record AiGeneratedRecipe(String method, int doseG, int waterMl, int waterTempC, String grindSize,
                                int brewSec, String steps, String flavorNotes) {
}
