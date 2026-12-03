package com.joyfe.library.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

// Provisional: @ResponseStatus hace que Spring responda con un 409 cuando sale esta excepción.
// En 07.05 lo quitaremos y las excepciones del dominio volverán a no saber nada de HTTP.
@ResponseStatus(HttpStatus.CONFLICT)
public class BookAlreadyExistsException extends LibraryException {

    public BookAlreadyExistsException(String isbn) {
        super("Ya existe un libro con ISBN " + isbn);
    }
}
