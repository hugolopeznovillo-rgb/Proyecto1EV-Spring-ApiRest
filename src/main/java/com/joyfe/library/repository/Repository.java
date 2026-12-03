package com.joyfe.library.repository;

import java.util.List;
import java.util.Optional;

// 04.06: findById ya no devuelve null, sino un Optional que puede estar vacío.
public interface Repository<T, ID> {

    T save(T item);

    Optional<T> findById(ID id);

    List<T> findAll();

    boolean deleteById(ID id);

    int count();
}
