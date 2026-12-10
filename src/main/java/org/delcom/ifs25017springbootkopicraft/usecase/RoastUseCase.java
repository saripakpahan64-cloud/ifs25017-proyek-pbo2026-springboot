package org.delcom.ifs25017springbootkopicraft.usecase;

import org.delcom.ifs25017springbootkopicraft.domain.Validation;
import org.delcom.ifs25017springbootkopicraft.domain.entity.ProductionSummary;
import org.delcom.ifs25017springbootkopicraft.domain.entity.RoastBatch;
import org.delcom.ifs25017springbootkopicraft.domain.entity.RoastLevelFilter;
import org.delcom.ifs25017springbootkopicraft.domain.entity.SortOption;
import org.delcom.ifs25017springbootkopicraft.domain.exception.DomainException;
import org.delcom.ifs25017springbootkopicraft.domain.exception.EntityNotFoundException;
import org.delcom.ifs25017springbootkopicraft.domain.repository.IBrewRecipeRepository;
import org.delcom.ifs25017springbootkopicraft.domain.repository.IRoastBatchRepository;
import java.time.LocalDateTime;
import java.util.List;

public class RoastUseCase {
    private final IRoastBatchRepository batches;
    private final IBrewRecipeRepository recipes;

    public RoastUseCase(IRoastBatchRepository batches, IBrewRecipeRepository recipes) {
        this.batches = batches;
        this.recipes = recipes;
    }

    public RoastBatch create(int userId, RoastBatchInput in) {
        RoastBatch batch = build(null, userId, in, LocalDateTime.now());
        batch.validate();
        return batches.save(batch);
    }

    public RoastBatch update(int requesterId, Integer batchId, RoastBatchInput in) {
        RoastBatch old = getOwned(requesterId, batchId);
        RoastBatch updated = build(old.getId(), requesterId, in, old.getCreatedAt());
        updated.validate();
        return batches.save(updated);
    }

    public void delete(int requesterId, Integer batchId) {
        RoastBatch batch = getOwned(requesterId, batchId);
        recipes.detachBatch(batch.getId());
        batches.deleteById(batch.getId());
    }

    public RoastBatch get(Integer id) {
        Validation.requireId("batch", id);
        return batches.findById(id).orElseThrow(() -> new EntityNotFoundException("Batch", id));
    }

    public List<RoastBatch> list(int userId, RoastLevelFilter filter, SortOption sort, String query) {
        RoastLevelFilter f = filter == null ? RoastLevelFilter.ALL : filter;
        SortOption s = sort == null ? SortOption.NEWEST_FIRST : sort;
        String q = query == null ? "" : query.trim().toLowerCase();
        return batches.findByUserId(userId).stream()
                .filter(b -> f.matches(b.getRoastLevel()))
                .filter(b -> q.isEmpty() || matches(b, q))
                .sorted(s.batchComparator())
                .toList();
    }

    public ProductionSummary summary(int userId) {
        List<RoastBatch> mine = batches.findByUserId(userId);
        long green = mine.stream().mapToLong(RoastBatch::getGreenWeightG).sum();
        double loss = mine.stream().mapToDouble(RoastBatch::weightLossPercent).average().orElse(0);
        double dtr = mine.stream().mapToDouble(RoastBatch::developmentRatio).average().orElse(0);
        return new ProductionSummary(mine.size(), green, loss, dtr, recipes.findByUserId(userId).size());
    }

    private RoastBatch getOwned(int requesterId, Integer batchId) {
        RoastBatch batch = get(batchId);
        if (batch.getUserId() != requesterId) {
            throw new DomainException("Anda hanya dapat mengubah data milik sendiri");
        }
        return batch;
    }

    private static boolean matches(RoastBatch b, String q) {
        return b.getBeanName().toLowerCase().contains(q)
                || (b.getOrigin() != null && b.getOrigin().toLowerCase().contains(q));
    }

    private static RoastBatch build(Integer id, int userId, RoastBatchInput in, LocalDateTime createdAt) {
        return new RoastBatch(id, userId, in.beanName() == null ? null : in.beanName().trim(), in.origin(),
                in.process(), in.greenWeightG(), in.roastedWeightG(), in.roastLevel(), in.firstCrackSec(),
                in.dropTempC(), in.durationSec(), in.notes(), in.photoPath(), createdAt);
    }
}
