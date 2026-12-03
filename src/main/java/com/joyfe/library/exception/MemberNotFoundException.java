package com.joyfe.library.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

// Provisional hasta 07.05: un 404 cuando sale esta excepción de un controller.
@ResponseStatus(HttpStatus.NOT_FOUND)
public class MemberNotFoundException extends LibraryException {

    public MemberNotFoundException(String memberId) {
        super("No existe ningún socio con id " + memberId);
    }
}
