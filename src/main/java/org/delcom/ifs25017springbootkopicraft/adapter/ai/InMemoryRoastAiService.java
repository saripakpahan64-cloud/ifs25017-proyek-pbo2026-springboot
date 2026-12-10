package org.delcom.ifs25017springbootkopicraft.adapter.ai;

import org.delcom.ifs25017springbootkopicraft.domain.entity.AiGeneratedRoastProfile;
import org.delcom.ifs25017springbootkopicraft.domain.repository.IRoastAiService;
import java.util.List;

/** AI palsu deterministik untuk unit test / mode tanpa kunci API. */
public class InMemoryRoastAiService implements IRoastAiService {
    @Override
    public List<AiGeneratedRoastProfile> generateProfiles(String prompt) {
        String p = prompt.toLowerCase();
        if (p.contains("dark")) {
            return List.of(new AiGeneratedRoastProfile(prompt.trim(), "Sumatra", "DARK", 480, 235, 780,
                    "Body tebal, cokelat pahit"));
        }
        if (p.contains("medium")) {
            return List.of(new AiGeneratedRoastProfile(prompt.trim(), "Colombia", "MEDIUM", 440, 215, 690,
                    "Seimbang, karamel"));
        }
        return List.of(new AiGeneratedRoastProfile(prompt.trim(), "Ethiopia", "LIGHT", 420, 200, 600,
                "Floral, citrus, asam cerah"));
    }
}
