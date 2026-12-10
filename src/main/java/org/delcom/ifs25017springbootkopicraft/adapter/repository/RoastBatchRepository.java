package org.delcom.ifs25017springbootkopicraft.adapter.repository;

import org.delcom.ifs25017springbootkopicraft.domain.entity.RoastBatch;
import org.delcom.ifs25017springbootkopicraft.domain.repository.IRoastBatchRepository;
import java.util.List;

public class RoastBatchRepository extends InMemoryRepository<RoastBatch> implements IRoastBatchRepository {
    public RoastBatchRepository() {
        super(RoastBatch::getId, RoastBatch::setId);
    }

    @Override
    public List<RoastBatch> findByUserId(int userId) {
        return findAll().stream().filter(b -> b.getUserId() == userId).toList();
    }
}
