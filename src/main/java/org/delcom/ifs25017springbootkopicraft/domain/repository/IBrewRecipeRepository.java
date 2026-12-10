package org.delcom.ifs25017springbootkopicraft.domain.repository;

import org.delcom.ifs25017springbootkopicraft.domain.entity.BrewRecipe;
import java.util.List;

public interface IBrewRecipeRepository extends IRepository<BrewRecipe, Integer> {
    List<BrewRecipe> findByUserId(int userId);

    /** Melepas keterkaitan resep dengan batch (batch_id menjadi null) sebelum batch dihapus. */
    int detachBatch(int batchId);
}
