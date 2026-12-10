package org.delcom.ifs25017springbootkopicraft.adapter.repository;

import org.delcom.ifs25017springbootkopicraft.domain.entity.BrewRecipe;
import org.delcom.ifs25017springbootkopicraft.domain.repository.IBrewRecipeRepository;
import java.util.List;

public class BrewRecipeRepository extends InMemoryRepository<BrewRecipe> implements IBrewRecipeRepository {
    public BrewRecipeRepository() {
        super(BrewRecipe::getId, BrewRecipe::setId);
    }

    @Override
    public List<BrewRecipe> findByUserId(int userId) {
        return findAll().stream().filter(r -> r.getUserId() == userId).toList();
    }

    @Override
    public int detachBatch(int batchId) {
        List<BrewRecipe> linked = findAll().stream()
                .filter(r -> r.getBatchId() != null && r.getBatchId() == batchId).toList();
        for (BrewRecipe r : linked) {
            save(new BrewRecipe(r.getId(), r.getUserId(), null, r.getMethod(), r.getDoseG(), r.getWaterMl(),
                    r.getWaterTempC(), r.getGrindSize(), r.getBrewSec(), r.getSteps(), r.getFlavorNotes(),
                    r.getCreatedAt()));
        }
        return linked.size();
    }
}
