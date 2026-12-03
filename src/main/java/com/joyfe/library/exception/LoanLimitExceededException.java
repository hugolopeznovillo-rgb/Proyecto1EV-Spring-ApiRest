package com.joyfe.library.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

// Provisional hasta 07.05: un 409 cuando sale esta excepción de un controller.
@ResponseStatus(HttpStatus.CONFLICT)
public class LoanLimitExceededException extends LibraryException {

    private final int maxLoans;

    public LoanLimitExceededException(String memberId, int maxLoans) {
        super("El socio " + memberId + " ya tiene " + maxLoans + " préstamo(s), su máximo");
        this.maxLoans = maxLoans;
    }

    public int getMaxLoans() {
        return maxLoans;
    }
}
