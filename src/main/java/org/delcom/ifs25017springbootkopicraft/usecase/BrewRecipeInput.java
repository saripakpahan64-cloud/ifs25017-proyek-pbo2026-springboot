package org.delcom.ifs25017springbootkopicraft.usecase;

import org.delcom.ifs25017springbootkopicraft.domain.entity.BrewMethod;

/** Data masukan pembuatan resep seduh. */
public record BrewRecipeInput(Integer batchId, BrewMethod method, int doseG, int waterMl, int waterTempC,
                              String grindSize, int brewSec, String steps, String flavorNotes) {
}
