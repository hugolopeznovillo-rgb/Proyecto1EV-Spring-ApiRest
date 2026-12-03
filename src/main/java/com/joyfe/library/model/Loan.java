package com.joyfe.library.model;

import java.time.LocalDate;

// Ahora el préstamo tiene identidad (id) y se guarda en su propio repositorio.
// returnDate es null mientras el libro no se ha devuelto.
public record Loan(Long id, String isbn, String memberId, LocalDate loanDate, LocalDate dueDate,
                   LocalDate returnDate) {

    public LoanStatus status() {
        return returnDate == null ? LoanStatus.ACTIVE : LoanStatus.RETURNED;
    }

    public boolean isActive() {
        return status() == LoanStatus.ACTIVE;
    }

    // Inmutable: devolver el libro crea un Loan nuevo con la fecha de devolución
    public Loan returnedOn(LocalDate date) {
        return new Loan(id, isbn, memberId, loanDate, dueDate, date);
    }
}
