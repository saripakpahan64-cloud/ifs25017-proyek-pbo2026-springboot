package org.delcom.ifs25017springbootkopicraft.adapter.ai;

import org.delcom.ifs25017springbootkopicraft.domain.entity.AiGeneratedRecipe;
import org.delcom.ifs25017springbootkopicraft.domain.repository.IBrewAiService;
import java.util.List;
import java.util.Map;

public class OpenAiBrewService implements IBrewAiService {
    static final String SYSTEM = "Anda barista profesional. Balas HANYA dengan JSON array tanpa teks lain."
            + " Setiap elemen berupa objek dengan field: method (V60|FRENCH_PRESS|AEROPRESS|ESPRESSO|MOKA_POT),"
            + " doseG (int), waterMl (int), waterTempC (int 70-100), grindSize (string), brewSec (int detik),"
            + " steps (string), flavorNotes (string).";

    private final ChatTransport transport;

    public OpenAiBrewService(ChatTransport transport) {
        this.transport = transport;
    }

    @Override
    public List<AiGeneratedRecipe> generateRecipes(String prompt) {
        List<Map<String, Object>> items = Json.extractObjectArray(transport.complete(SYSTEM, prompt));
        return items.stream().map(m -> new AiGeneratedRecipe(
                AiFields.text(m, "method", true), AiFields.integer(m, "doseG"),
                AiFields.integer(m, "waterMl"), AiFields.integer(m, "waterTempC"),
                AiFields.text(m, "grindSize", true), AiFields.integer(m, "brewSec"),
                AiFields.text(m, "steps", true), AiFields.text(m, "flavorNotes", false))).toList();
    }
}
