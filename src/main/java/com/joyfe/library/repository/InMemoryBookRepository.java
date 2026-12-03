package com.joyfe.library.repository;

import com.joyfe.library.model.Book;
import com.joyfe.library.model.Genre;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

// Implementación en memoria del patrón Repository. Quien la usa solo conoce BookRepository:
// en 09.05 la cambiaremos por una implementación JDBC sin tocar BookService.
@Repository
public class InMemoryBookRepository implements BookRepository {

    private final Map<String, Book> books = new ConcurrentHashMap<>();

    @Override
    public Book save(Book book) {
        books.put(book.getIsbn(), book);
        return book;
    }

    @Override
    public Optional<Book> findById(String isbn) {
        return Optional.ofNullable(books.get(isbn));
    }

    @Override
    public List<Book> findAll() {
        return books.values().stream()
                .sorted(Comparator.comparing(Book::getTitle))
                .toList();
    }

    @Override
    public boolean deleteById(String isbn) {
        return books.remove(isbn) != null;
    }

    @Override
    public int count() {
        return books.size();
    }

    @Override
    public List<Book> findByGenre(Genre genre) {
        return findAll().stream()
                .filter(book -> book.getGenre() == genre)
                .toList();
    }

    @Override
    public List<Book> findAvailable() {
        return findAll().stream()
                .filter(Book::isAvailable)
                .toList();
    }
}
