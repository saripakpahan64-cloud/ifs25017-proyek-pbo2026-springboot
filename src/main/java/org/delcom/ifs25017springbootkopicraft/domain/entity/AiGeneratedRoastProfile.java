package org.delcom.ifs25017springbootkopicraft.domain.entity;

/** Hasil mentah AI untuk profil roasting (belum disimpan). */
public record AiGeneratedRoastProfile(String beanName, String origin, String roastLevel,
                                      int firstCrackSec, int dropTempC, int durationSec, String notes) {
}
