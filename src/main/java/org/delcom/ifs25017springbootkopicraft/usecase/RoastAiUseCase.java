package org.delcom.ifs25017springbootkopicraft.usecase;

import org.delcom.ifs25017springbootkopicraft.domain.entity.AiGeneratedRoastProfile;
import org.delcom.ifs25017springbootkopicraft.domain.entity.BeanProcess;
import org.delcom.ifs25017springbootkopicraft.domain.entity.RoastBatch;
import org.delcom.ifs25017springbootkopicraft.domain.entity.RoastLevel;
import org.delcom.ifs25017springbootkopicraft.domain.exception.DomainException;
import org.delcom.ifs25017springbootkopicraft.domain.exception.ValidationException;
import org.delcom.ifs25017springbootkopicraft.domain.repository.IRoastAiService;
import java.util.List;

public class RoastAiUseCase {
    private final IRoastAiService ai;
    private final RoastUseCase roast;

    public RoastAiUseCase(IRoastAiService ai, RoastUseCase roast) {
        this.ai = ai;
        this.roast = roast;
    }

    public List<AiGeneratedRoastProfile> generate(String prompt) {
        if (prompt == null || prompt.isBlank()) {
            throw new ValidationException("Deskripsi biji tidak boleh kosong");
        }
        List<AiGeneratedRoastProfile> result;
        try {
            result = ai.generateProfiles(prompt.trim());
        } catch (DomainException e) {
            throw e;
        } catch (RuntimeException e) {
            throw new DomainException("Layanan AI gagal: " + e.getMessage(), e);
        }
        if (result == null || result.isEmpty()) {
            throw new ValidationException("AI tidak menghasilkan profil roasting");
        }
        for (AiGeneratedRoastProfile p : result) {
            RoastLevel.parse(p.roastLevel());
        }
        return result;
    }

    /** Menyimpan profil hasil AI sebagai batch; berat dan proses diisi pengguna. */
    public RoastBatch save(int userId, AiGeneratedRoastProfile p, BeanProcess process, int greenWeightG,
                           int roastedWeightG) {
        RoastBatchInput in = new RoastBatchInput(p.beanName(), p.origin(), process, greenWeightG,
                roastedWeightG, RoastLevel.parse(p.roastLevel()), p.firstCrackSec(), p.dropTempC(),
                p.durationSec(), p.notes(), null);
        return roast.create(userId, in);
    }
}
