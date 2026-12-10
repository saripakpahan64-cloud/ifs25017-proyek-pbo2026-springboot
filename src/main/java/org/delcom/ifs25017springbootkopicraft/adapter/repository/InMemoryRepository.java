package org.delcom.ifs25017springbootkopicraft.adapter.repository;

import org.delcom.ifs25017springbootkopicraft.domain.repository.IRepository;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Function;

/** Implementasi generik IRepository di memori (untuk unit test). */
public class InMemoryRepository<T> implements IRepository<T, Integer> {
    private final Map<Integer, T> store = new LinkedHashMap<>();
    private final Function<T, Integer> idGetter;
    private final BiConsumer<T, Integer> idSetter;
    private int nextId = 1;

    public InMemoryRepository(Function<T, Integer> idGetter, BiConsumer<T, Integer> idSetter) {
        this.idGetter = idGetter;
        this.idSetter = idSetter;
    }

    @Override
    public synchronized T save(T entity) {
        Integer id = idGetter.apply(entity);
        if (id == null) {
            id = nextId++;
            idSetter.accept(entity, id);
        }
        store.put(id, entity);
        return entity;
    }

    @Override
    public synchronized Optional<T> findById(Integer id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public synchronized List<T> findAll() {
        return new ArrayList<>(store.values());
    }

    @Override
    public synchronized boolean deleteById(Integer id) {
        return store.remove(id) != null;
    }
}
