package com.joyfe.library.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

// Provisional hasta 07.05: un 409 cuando sale esta excepción de un controller.
@ResponseStatus(HttpStatus.CONFLICT)
public class NoCopiesAvailableException extends LibraryException {

    public NoCopiesAvailableException(String title) {
        super("No quedan ejemplares disponibles de «" + title + "»");
    }
}
