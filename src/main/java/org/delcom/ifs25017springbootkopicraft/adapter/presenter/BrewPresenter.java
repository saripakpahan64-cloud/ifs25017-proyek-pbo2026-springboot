package org.delcom.ifs25017springbootkopicraft.adapter.presenter;

import org.delcom.ifs25017springbootkopicraft.domain.entity.BrewRecipe;
import java.util.Locale;

public class BrewPresenter {
    public String ratio(BrewRecipe r) {
        return String.format(Locale.US, "1:%.2f", r.brewRatio());
    }

    public String duration(int seconds) {
        return String.format("%02d:%02d", seconds / 60, seconds % 60);
    }

    public String temperature(int celsius) {
        return celsius + " °C";
    }

    public String format(BrewRecipe r) {
        return String.format(Locale.US, "Resep: %s | %.2f g : %.2f ml (%s) | %s | %s", r.getMethod().label(),
                (double) r.getDoseG(), (double) r.getWaterMl(), ratio(r), temperature(r.getWaterTempC()),
                duration(r.getBrewSec()));
    }
}
