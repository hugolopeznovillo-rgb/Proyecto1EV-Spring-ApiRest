package com.joyfe.library.mapper;

import com.joyfe.library.dto.BookRequest;
import com.joyfe.library.dto.BookResponse;
import com.joyfe.library.dto.BookSummaryResponse;
import com.joyfe.library.model.Book;
import org.springframework.stereotype.Component;

// Convierte entre la clase del modelo y los DTOs. Es el único sitio que conoce los dos lados.
@Component
public class BookMapper {

    public Book toEntity(BookRequest request) {
        return new Book(request.isbn(), request.title(), request.author(), request.genre(), request.copies());
    }

    public BookResponse toResponse(Book book) {
        return new BookResponse(
                book.getIsbn(),
                book.getTitle(),
                book.getAuthor(),
                book.getGenre(),
                book.getGenre().getLabel(),
                book.getAvailableCopies(),
                book.isAvailable());
    }

    public BookSummaryResponse toSummary(Book book) {
        return new BookSummaryResponse(book.getIsbn(), book.getTitle(), book.isAvailable());
    }
}
