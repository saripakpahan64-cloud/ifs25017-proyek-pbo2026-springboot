package org.delcom.ifs25017springbootkopicraft.domain.entity;

import org.delcom.ifs25017springbootkopicraft.domain.exception.ValidationException;
import java.time.LocalDateTime;

public class RoastBatch {
    public static final int MIN_DROP_TEMP_C = 150;
    public static final int MAX_DROP_TEMP_C = 260;

    private Integer id;
    private final int userId;
    private final String beanName;
    private final String origin;
    private final BeanProcess process;
    private final int greenWeightG;
    private final int roastedWeightG;
    private final RoastLevel roastLevel;
    private final int firstCrackSec;
    private final int dropTempC;
    private final int durationSec;
    private final String notes;
    private final String photoPath;
    private final LocalDateTime createdAt;

    public RoastBatch(Integer id, int userId, String beanName, String origin, BeanProcess process,
                      int greenWeightG, int roastedWeightG, RoastLevel roastLevel, int firstCrackSec,
                      int dropTempC, int durationSec, String notes, String photoPath,
                      LocalDateTime createdAt) {
        this.id = id;
        this.userId = userId;
        this.beanName = beanName;
        this.origin = origin;
        this.process = process;
        this.greenWeightG = greenWeightG;
        this.roastedWeightG = roastedWeightG;
        this.roastLevel = roastLevel;
        this.firstCrackSec = firstCrackSec;
        this.dropTempC = dropTempC;
        this.durationSec = durationSec;
        this.notes = notes;
        this.photoPath = photoPath;
        this.createdAt = createdAt;
    }

    /** (hijau - sangrai) / hijau * 100 */
    public double weightLossPercent() {
        return (greenWeightG - roastedWeightG) * 100.0 / greenWeightG;
    }

    /** Development Time Ratio: (durasi - first crack) / durasi * 100 */
    public double developmentRatio() {
        return (durationSec - firstCrackSec) * 100.0 / durationSec;
    }

    public void validate() {
        if (userId <= 0) {
            throw new ValidationException("ID pengguna tidak valid");
        }
        if (beanName == null || beanName.isBlank()) {
            throw new ValidationException("Nama biji tidak boleh kosong");
        }
        if (process == null) {
            throw new ValidationException("Proses biji wajib dipilih");
        }
        if (roastLevel == null) {
            throw new ValidationException("Level roasting wajib dipilih");
        }
        if (greenWeightG <= 0) {
            throw new ValidationException("Berat hijau harus lebih besar dari 0");
        }
        if (roastedWeightG <= 0) {
            throw new ValidationException("Berat sangrai harus lebih besar dari 0");
        }
        if (roastedWeightG >= greenWeightG) {
            throw new ValidationException("Berat sangrai harus lebih kecil dari berat hijau");
        }
        if (durationSec <= 0) {
            throw new ValidationException("Durasi harus lebih besar dari 0");
        }
        if (firstCrackSec <= 0) {
            throw new ValidationException("First crack harus lebih besar dari 0");
        }
        if (firstCrackSec >= durationSec) {
            throw new ValidationException("First crack harus lebih kecil dari durasi total");
        }
        if (dropTempC < MIN_DROP_TEMP_C || dropTempC > MAX_DROP_TEMP_C) {
            throw new ValidationException("Suhu drop harus antara " + MIN_DROP_TEMP_C + " dan "
                    + MAX_DROP_TEMP_C + " °C");
        }
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public int getUserId() { return userId; }
    public String getBeanName() { return beanName; }
    public String getOrigin() { return origin; }
    public BeanProcess getProcess() { return process; }
    public int getGreenWeightG() { return greenWeightG; }
    public int getRoastedWeightG() { return roastedWeightG; }
    public RoastLevel getRoastLevel() { return roastLevel; }
    public int getFirstCrackSec() { return firstCrackSec; }
    public int getDropTempC() { return dropTempC; }
    public int getDurationSec() { return durationSec; }
    public String getNotes() { return notes; }
    public String getPhotoPath() { return photoPath; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
