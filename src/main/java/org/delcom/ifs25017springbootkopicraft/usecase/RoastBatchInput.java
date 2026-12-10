package org.delcom.ifs25017springbootkopicraft.usecase;

import org.delcom.ifs25017springbootkopicraft.domain.entity.BeanProcess;
import org.delcom.ifs25017springbootkopicraft.domain.entity.RoastLevel;

/** Data masukan pembuatan/perubahan batch roasting. */
public record RoastBatchInput(String beanName, String origin, BeanProcess process, int greenWeightG,
                              int roastedWeightG, RoastLevel roastLevel, int firstCrackSec, int dropTempC,
                              int durationSec, String notes, String photoPath) {
}
