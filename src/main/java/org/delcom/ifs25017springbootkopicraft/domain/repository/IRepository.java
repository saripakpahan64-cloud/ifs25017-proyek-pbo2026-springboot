package org.delcom.ifs25017springbootkopicraft.domain.repository;

import java.util.List;
import java.util.Optional;

/** Port generik CRUD. save() melakukan insert bila ID masih null, selain itu update. */
public interface IRepository<T, ID> {
    T save(T entity);

    Optional<T> findById(ID id);

    List<T> findAll();

    boolean deleteById(ID id);
}
