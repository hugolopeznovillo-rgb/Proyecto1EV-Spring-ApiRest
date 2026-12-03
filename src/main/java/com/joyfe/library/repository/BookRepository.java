package com.joyfe.library.repository;

import com.joyfe.library.model.Book;
import com.joyfe.library.model.Genre;

import java.util.List;

// Interfaz específica: hereda las operaciones genéricas y añade las propias de los libros.
public interface BookRepository extends Repository<Book, String> {

    List<Book> findByGenre(Genre genre);

    List<Book> findAvailable();
}
