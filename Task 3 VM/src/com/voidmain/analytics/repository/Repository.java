package com.voidmain.analytics.repository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

public class Repository<T, ID> {
    private final Map<ID, T> storage = new HashMap<>();
    private final Function<T, ID> idExtractor;

    public Repository(Function<T, ID> idExtractor) {
        this.idExtractor = idExtractor;
    }

    public void save(T item) {
        ID id = idExtractor.apply(item);
        storage.put(id, item);
    }

    public Optional<T> findById(ID id) {
        return Optional.ofNullable(storage.get(id));
    }

    public List<T> findAll() {
        return new ArrayList<>(storage.values());
    }
}