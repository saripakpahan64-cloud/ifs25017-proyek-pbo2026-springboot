package org.delcom.ifs25017springbootkopicraft.adapter.presenter;

import org.delcom.ifs25017springbootkopicraft.domain.entity.ProductionSummary;
import org.delcom.ifs25017springbootkopicraft.domain.entity.RoastBatch;
import java.util.Locale;

public class RoastPresenter {
    public String weight(int grams) {
        return String.format(Locale.US, "%,.2f g", (double) grams);
    }

    public String percent(double value) {
        return String.format(Locale.US, "%.2f%%", value);
    }

    public String duration(int seconds) {
        return String.format("%02d:%02d", seconds / 60, seconds % 60);
    }

    public String temperature(int celsius) {
        return celsius + " °C";
    }

    public String format(RoastBatch b) {
        return String.format(Locale.US, "[%d] %s | %s -> %s | Loss %s | [%s]%nDTR: %s | Drop: %s | Durasi: %s",
                b.getId(), b.getBeanName(), weight(b.getGreenWeightG()), weight(b.getRoastedWeightG()),
                percent(b.weightLossPercent()), b.getRoastLevel().label(), percent(b.developmentRatio()),
                temperature(b.getDropTempC()), duration(b.getDurationSec()));
    }

    public String summaryLine(ProductionSummary s) {
        return "Rata-rata Weight Loss: " + percent(s.avgWeightLossPercent()) + " | Rata-rata DTR: "
                + percent(s.avgDtrPercent());
    }
}
