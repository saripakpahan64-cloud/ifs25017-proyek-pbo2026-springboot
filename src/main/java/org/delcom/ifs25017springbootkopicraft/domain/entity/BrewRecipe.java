package org.delcom.ifs25017springbootkopicraft.domain.entity;

import org.delcom.ifs25017springbootkopicraft.domain.exception.ValidationException;
import java.time.LocalDateTime;

public class BrewRecipe {
    public static final int MIN_WATER_TEMP_C = 70;
    public static final int MAX_WATER_TEMP_C = 100;

    private Integer id;
    private final int userId;
    private final Integer batchId;
    private final BrewMethod method;
    private final int doseG;
    private final int waterMl;
    private final int waterTempC;
    private final String grindSize;
    private final int brewSec;
    private final String steps;
    private final String flavorNotes;
    private final LocalDateTime createdAt;

    public BrewRecipe(Integer id, int userId, Integer batchId, BrewMethod method, int doseG, int waterMl,
                      int waterTempC, String grindSize, int brewSec, String steps, String flavorNotes,
                      LocalDateTime createdAt) {
        this.id = id;
        this.userId = userId;
        this.batchId = batchId;
        this.method = method;
        this.doseG = doseG;
        this.waterMl = waterMl;
        this.waterTempC = waterTempC;
        this.grindSize = grindSize;
        this.brewSec = brewSec;
        this.steps = steps;
        this.flavorNotes = flavorNotes;
        this.createdAt = createdAt;
    }

    /** Rasio seduh = air (ml) / dosis (g); ditampilkan sebagai 1:16.00. */
    public double brewRatio() {
        return (double) waterMl / doseG;
    }

    public void validate() {
        if (userId <= 0) {
            throw new ValidationException("ID pengguna tidak valid");
        }
        if (batchId != null && batchId <= 0) {
            throw new ValidationException("ID batch tidak valid");
        }
        if (method == null) {
            throw new ValidationException("Metode seduh wajib dipilih");
        }
        if (doseG <= 0) {
            throw new ValidationException("Dosis harus lebih besar dari 0");
        }
        if (waterMl <= 0) {
            throw new ValidationException("Volume air harus lebih besar dari 0");
        }
        if (waterTempC < MIN_WATER_TEMP_C || waterTempC > MAX_WATER_TEMP_C) {
            throw new ValidationException("Suhu air harus antara " + MIN_WATER_TEMP_C + " dan "
                    + MAX_WATER_TEMP_C + " °C");
        }
        if (grindSize == null || grindSize.isBlank()) {
            throw new ValidationException("Ukuran giling tidak boleh kosong");
        }
        if (brewSec <= 0) {
            throw new ValidationException("Waktu seduh harus lebih besar dari 0");
        }
        if (steps == null || steps.isBlank()) {
            throw new ValidationException("Langkah seduh tidak boleh kosong");
        }
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public int getUserId() { return userId; }
    public Integer getBatchId() { return batchId; }
    public BrewMethod getMethod() { return method; }
    public int getDoseG() { return doseG; }
    public int getWaterMl() { return waterMl; }
    public int getWaterTempC() { return waterTempC; }
    public String getGrindSize() { return grindSize; }
    public int getBrewSec() { return brewSec; }
    public String getSteps() { return steps; }
    public String getFlavorNotes() { return flavorNotes; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
