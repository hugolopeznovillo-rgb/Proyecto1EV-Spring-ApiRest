package com.joyfe.music.repository;

import com.joyfe.music.model.Book;
import com.joyfe.music.model.Genre;

import java.util.List;

// Interfaz específica: hereda las operaciones genéricas y añade las propias de los libros.
public interface BookRepository extends Repository<Book, String> {

    List<Book> findByGenre(Genre genre);

    List<Book> findAvailable();
}
