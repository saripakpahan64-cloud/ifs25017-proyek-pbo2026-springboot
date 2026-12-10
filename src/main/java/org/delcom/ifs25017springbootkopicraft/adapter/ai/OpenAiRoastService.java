package org.delcom.ifs25017springbootkopicraft.adapter.ai;

import org.delcom.ifs25017springbootkopicraft.domain.entity.AiGeneratedRoastProfile;
import org.delcom.ifs25017springbootkopicraft.domain.repository.IRoastAiService;
import java.util.List;
import java.util.Map;

public class OpenAiRoastService implements IRoastAiService {
    static final String SYSTEM = "Anda roaster kopi profesional. Balas HANYA dengan JSON array tanpa teks lain."
            + " Setiap elemen berupa objek dengan field: beanName (string), origin (string),"
            + " roastLevel (LIGHT|MEDIUM|DARK), firstCrackSec (int detik), dropTempC (int 150-260),"
            + " durationSec (int detik total), notes (string).";

    private final ChatTransport transport;

    public OpenAiRoastService(ChatTransport transport) {
        this.transport = transport;
    }

    @Override
    public List<AiGeneratedRoastProfile> generateProfiles(String prompt) {
        List<Map<String, Object>> items = Json.extractObjectArray(transport.complete(SYSTEM, prompt));
        return items.stream().map(m -> new AiGeneratedRoastProfile(
                AiFields.text(m, "beanName", true), AiFields.text(m, "origin", false),
                AiFields.text(m, "roastLevel", true), AiFields.integer(m, "firstCrackSec"),
                AiFields.integer(m, "dropTempC"), AiFields.integer(m, "durationSec"),
                AiFields.text(m, "notes", false))).toList();
    }
}
