package com.joyfe.music.dto;

import com.joyfe.music.model.LoanStatus;

import java.time.LocalDate;

public record LoanResponse(Long id, String isbn, String title, String memberId, String memberName,
                           LocalDate loanDate, LocalDate dueDate, LocalDate returnDate, LoanStatus status) {
}
