package com.joyfe.library.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

// Provisional hasta 07.05: un 404 cuando sale esta excepción de un controller.
@ResponseStatus(HttpStatus.NOT_FOUND)
public class BookNotFoundException extends LibraryException {

    private final String isbn;

    public BookNotFoundException(String isbn) {
        super("No existe ningún libro con ISBN " + isbn);
        this.isbn = isbn;
    }

    public String getIsbn() {
        return isbn;
    }
}
