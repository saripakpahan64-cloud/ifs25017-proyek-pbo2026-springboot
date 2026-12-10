package org.delcom.ifs25017springbootkopicraft.adapter.ai;

import org.delcom.ifs25017springbootkopicraft.domain.entity.AiGeneratedRecipe;
import org.delcom.ifs25017springbootkopicraft.domain.repository.IBrewAiService;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** AI palsu deterministik untuk unit test / mode tanpa kunci API. */
public class InMemoryBrewAiService implements IBrewAiService {
    private static final Pattern DOSE = Pattern.compile("(\\d+)\\s*g\\b");
    private static final Pattern COUNT = Pattern.compile("(\\d+)\\s*resep");

    @Override
    public List<AiGeneratedRecipe> generateRecipes(String prompt) {
        String p = prompt.toLowerCase();
        int dose = find(DOSE, p, 15);
        int count = Math.max(1, Math.min(5, find(COUNT, p, 1)));
        String method = p.contains("french") ? "FRENCH_PRESS" : p.contains("aeropress") ? "AEROPRESS"
                : p.contains("espresso") ? "ESPRESSO" : p.contains("moka") ? "MOKA_POT" : "V60";
        int ratio = switch (method) {
            case "ESPRESSO" -> 2;
            case "MOKA_POT" -> 8;
            case "FRENCH_PRESS" -> 15;
            default -> 16;
        };
        List<AiGeneratedRecipe> out = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            out.add(new AiGeneratedRecipe(method, dose, dose * ratio, 93 - i, "medium-fine", 180 + i * 15,
                    "Bloom 30 detik, tuang bertahap hingga volume tercapai", "floral, citrus, teh hitam"));
        }
        return out;
    }

    private static int find(Pattern pattern, String text, int fallback) {
        Matcher m = pattern.matcher(text);
        return m.find() ? Integer.parseInt(m.group(1)) : fallback;
    }
}
