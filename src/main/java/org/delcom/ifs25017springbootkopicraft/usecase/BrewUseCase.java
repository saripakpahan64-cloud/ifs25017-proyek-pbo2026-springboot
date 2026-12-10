package org.delcom.ifs25017springbootkopicraft.usecase;

import org.delcom.ifs25017springbootkopicraft.domain.Validation;
import org.delcom.ifs25017springbootkopicraft.domain.entity.BrewMethodFilter;
import org.delcom.ifs25017springbootkopicraft.domain.entity.BrewRecipe;
import org.delcom.ifs25017springbootkopicraft.domain.entity.RoastBatch;
import org.delcom.ifs25017springbootkopicraft.domain.entity.SortOption;
import org.delcom.ifs25017springbootkopicraft.domain.exception.DomainException;
import org.delcom.ifs25017springbootkopicraft.domain.exception.EntityNotFoundException;
import org.delcom.ifs25017springbootkopicraft.domain.repository.IBrewRecipeRepository;
import org.delcom.ifs25017springbootkopicraft.domain.repository.IRoastBatchRepository;
import java.time.LocalDateTime;
import java.util.List;

public class BrewUseCase {
    private final IBrewRecipeRepository recipes;
    private final IRoastBatchRepository batches;

    public BrewUseCase(IBrewRecipeRepository recipes, IRoastBatchRepository batches) {
        this.recipes = recipes;
        this.batches = batches;
    }

    public BrewRecipe create(int userId, BrewRecipeInput in) {
        BrewRecipe recipe = new BrewRecipe(null, userId, in.batchId(), in.method(), in.doseG(), in.waterMl(),
                in.waterTempC(), in.grindSize() == null ? null : in.grindSize().trim(), in.brewSec(),
                in.steps(), in.flavorNotes(), LocalDateTime.now());
        recipe.validate();
        if (in.batchId() != null) {
            RoastBatch batch = batches.findById(in.batchId())
                    .orElseThrow(() -> new EntityNotFoundException("Batch", in.batchId()));
            if (batch.getUserId() != userId) {
                throw new DomainException("Batch yang dipilih bukan milik Anda");
            }
        }
        return recipes.save(recipe);
    }

    public BrewRecipe get(Integer id) {
        Validation.requireId("resep", id);
        return recipes.findById(id).orElseThrow(() -> new EntityNotFoundException("Resep", id));
    }

    public void delete(int requesterId, Integer recipeId) {
        BrewRecipe recipe = get(recipeId);
        if (recipe.getUserId() != requesterId) {
            throw new DomainException("Anda hanya dapat menghapus data milik sendiri");
        }
        recipes.deleteById(recipe.getId());
    }

    public List<BrewRecipe> list(int userId, BrewMethodFilter filter, SortOption sort, String query) {
        BrewMethodFilter f = filter == null ? BrewMethodFilter.ALL : filter;
        SortOption s = sort == null ? SortOption.NEWEST_FIRST : sort;
        String q = query == null ? "" : query.trim().toLowerCase();
        return recipes.findByUserId(userId).stream()
                .filter(r -> f.matches(r.getMethod()))
                .filter(r -> q.isEmpty() || matches(r, q))
                .sorted(s.recipeComparator())
                .toList();
    }

    private static boolean matches(BrewRecipe r, String q) {
        return r.getMethod().label().toLowerCase().contains(q)
                || r.getGrindSize().toLowerCase().contains(q)
                || (r.getFlavorNotes() != null && r.getFlavorNotes().toLowerCase().contains(q));
    }
}
