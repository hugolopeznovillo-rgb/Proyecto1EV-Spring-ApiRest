package com.joyfe.library.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

// Provisional hasta 07.05: un 409 cuando sale esta excepción de un controller.
@ResponseStatus(HttpStatus.CONFLICT)
public class MemberHasLoansException extends LibraryException {

    public MemberHasLoansException(String memberId, int loans) {
        super("El socio " + memberId + " tiene " + loans + " libro(s) prestado(s) y no se puede dar de baja");
    }
}
