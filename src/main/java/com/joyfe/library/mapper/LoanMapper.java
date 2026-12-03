package com.joyfe.library.mapper;

import com.joyfe.library.dto.LoanResponse;
import com.joyfe.library.model.Book;
import com.joyfe.library.model.Loan;
import com.joyfe.library.model.Member;
import org.springframework.stereotype.Component;

@Component
public class LoanMapper {

    public LoanResponse toResponse(Loan loan, Book book, Member member) {
        return new LoanResponse(loan.id(), loan.isbn(), book.getTitle(), member.id(), member.name(),
                loan.loanDate(), loan.dueDate(), loan.returnDate(), loan.status());
    }
}
