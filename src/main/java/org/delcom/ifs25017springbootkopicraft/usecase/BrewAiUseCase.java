package org.delcom.ifs25017springbootkopicraft.usecase;

import org.delcom.ifs25017springbootkopicraft.domain.entity.AiGeneratedRecipe;
import org.delcom.ifs25017springbootkopicraft.domain.entity.BrewMethod;
import org.delcom.ifs25017springbootkopicraft.domain.entity.BrewRecipe;
import org.delcom.ifs25017springbootkopicraft.domain.entity.RoastBatch;
import org.delcom.ifs25017springbootkopicraft.domain.exception.DomainException;
import org.delcom.ifs25017springbootkopicraft.domain.exception.ValidationException;
import org.delcom.ifs25017springbootkopicraft.domain.repository.IBrewAiService;
import java.util.List;

public class BrewAiUseCase {
    private final IBrewAiService ai;
    private final BrewUseCase brew;
    private final RoastUseCase roast;

    public BrewAiUseCase(IBrewAiService ai, BrewUseCase brew, RoastUseCase roast) {
        this.ai = ai;
        this.brew = brew;
        this.roast = roast;
    }

    /** Menyusun prompt dari profil batch roasting yang dipilih. */
    public String promptForBatch(int userId, Integer batchId, String extra) {
        RoastBatch b = roast.get(batchId);
        if (b.getUserId() != userId) {
            throw new DomainException("Batch yang dipilih bukan milik Anda");
        }
        StringBuilder sb = new StringBuilder("Buat resep seduh untuk biji ")
                .append(b.getBeanName());
        if (b.getOrigin() != null && !b.getOrigin().isBlank()) {
            sb.append(" asal ").append(b.getOrigin());
        }
        sb.append(", proses ").append(b.getProcess().label().toLowerCase())
                .append(", level roasting ").append(b.getRoastLevel().label().toLowerCase())
                .append(", suhu drop ").append(b.getDropTempC()).append(" C, DTR ")
                .append(String.format(java.util.Locale.US, "%.1f", b.developmentRatio())).append('%');
        if (extra != null && !extra.isBlank()) {
            sb.append(". ").append(extra.trim());
        }
        return sb.toString();
    }

    public List<AiGeneratedRecipe> generate(String prompt) {
        if (prompt == null || prompt.isBlank()) {
            throw new ValidationException("Prompt tidak boleh kosong");
        }
        List<AiGeneratedRecipe> result;
        try {
            result = ai.generateRecipes(prompt.trim());
        } catch (DomainException e) {
            throw e;
        } catch (RuntimeException e) {
            throw new DomainException("Layanan AI gagal: " + e.getMessage(), e);
        }
        if (result == null || result.isEmpty()) {
            throw new ValidationException("AI tidak menghasilkan resep");
        }
        for (AiGeneratedRecipe r : result) {
            validate(r);
        }
        return result;
    }

    public BrewRecipe save(int userId, Integer batchId, AiGeneratedRecipe r) {
        return brew.create(userId, toInput(batchId, r));
    }

    /** Validasi keluaran AI: metode ada di BrewMethod, angka positif, suhu air 70-100. */
    private static void validate(AiGeneratedRecipe r) {
        BrewRecipeInput in = toInput(null, r);
        new BrewRecipe(null, 1, null, in.method(), in.doseG(), in.waterMl(), in.waterTempC(),
                in.grindSize(), in.brewSec(), in.steps(), in.flavorNotes(), null).validate();
    }

    private static BrewRecipeInput toInput(Integer batchId, AiGeneratedRecipe r) {
        return new BrewRecipeInput(batchId, BrewMethod.parse(r.method()), r.doseG(), r.waterMl(),
                r.waterTempC(), r.grindSize(), r.brewSec(), r.steps(), r.flavorNotes());
    }
}
