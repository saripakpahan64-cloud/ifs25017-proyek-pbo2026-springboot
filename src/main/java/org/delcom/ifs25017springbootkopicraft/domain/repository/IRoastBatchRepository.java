package org.delcom.ifs25017springbootkopicraft.domain.repository;

import org.delcom.ifs25017springbootkopicraft.domain.entity.RoastBatch;
import java.util.List;

public interface IRoastBatchRepository extends IRepository<RoastBatch, Integer> {
    List<RoastBatch> findByUserId(int userId);
}
