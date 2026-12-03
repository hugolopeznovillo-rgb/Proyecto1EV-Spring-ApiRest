package com.joyfe.library.service;

import com.joyfe.library.config.LibraryProperties;
import com.joyfe.library.dto.LoanRequest;
import com.joyfe.library.dto.LoanResponse;
import com.joyfe.library.exception.LoanAlreadyReturnedException;
import com.joyfe.library.exception.LoanNotFoundException;
import com.joyfe.library.mapper.LoanMapper;
import com.joyfe.library.model.Book;
import com.joyfe.library.model.Loan;
import com.joyfe.library.model.Member;
import com.joyfe.library.repository.LoanRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

// El mostrador de préstamos: presta, devuelve, calcula fechas y emite justificantes.
@Service
public class LoanDesk {

    private static final Logger log = LoggerFactory.getLogger(LoanDesk.class);

    private final LoanService loanService;
    private final FineService fineService;
    private final LoanRepository loanRepository;
    private final Clock clock;
    private final ObjectProvider<LoanReceipt> receipts;
    private final LibraryProperties properties;
    private final LoanMapper loanMapper;

    public LoanDesk(LoanService loanService, FineService fineService, LoanRepository loanRepository, Clock clock,
                    ObjectProvider<LoanReceipt> receipts, LibraryProperties properties, LoanMapper loanMapper) {
        this.loanService = loanService;
        this.fineService = fineService;
        this.loanRepository = loanRepository;
        this.clock = clock;
        this.receipts = receipts;
        this.properties = properties;
        this.loanMapper = loanMapper;
    }

    public LoanResponse checkout(LoanRequest request) {
        return toResponse(checkout(request.isbn(), request.memberId()));
    }

    public Loan checkout(String isbn, String memberId) {
        Member member = loanService.findMember(memberId);
        loanService.lend(isbn, memberId);
        LocalDate today = LocalDate.now(clock);
        LocalDate dueDate = today.plusDays(properties.rulesFor(member.type()).loanDays());
        Loan loan = loanRepository.save(new Loan(loanRepository.nextId(), isbn, memberId, today, dueDate, null));
        log.info("Préstamo {} registrado: {} a {}, devolver antes del {}", loan.id(), isbn, memberId, dueDate);
        return loan;
    }

    public LoanResponse findById(Long id) {
        return toResponse(getLoan(id));
    }

    // Devuelve el libro: fecha de devolución, ejemplar de vuelta y aviso si hay multa
    public LoanResponse returnLoan(Long id) {
        Loan loan = getLoan(id);
        if (!loan.isActive()) {
            throw new LoanAlreadyReturnedException(id);
        }
        Loan returned = loanRepository.save(loan.returnedOn(LocalDate.now(clock)));
        loanService.findBook(loan.isbn()).returnCopy();
        int fine = fineOnReturn(loan, returned.returnDate());
        log.info("Préstamo {} devuelto; multa: {} céntimos", id, fine);
        return toResponse(returned);
    }

    public List<String> receipt(List<Loan> loans) {
        LoanReceipt receipt = receipts.getObject();
        receipt.addLine("Justificante de préstamo");
        for (Loan loan : loans) {
            Book book = loanService.findBook(loan.isbn());
            receipt.addLine(book.getTitle() + " -> devolver antes del " + loan.dueDate());
        }
        return receipt.lines();
    }

    public int fineOnReturn(Loan loan, LocalDate returnDate) {
        long daysLate = ChronoUnit.DAYS.between(loan.dueDate(), returnDate);
        return fineService.fineCents(loan.memberId(), daysLate, false);
    }

    private Loan getLoan(Long id) {
        return loanRepository.findById(id)
                .orElseThrow(() -> new LoanNotFoundException(id));
    }

    private LoanResponse toResponse(Loan loan) {
        return loanMapper.toResponse(loan, loanService.findBook(loan.isbn()), loanService.findMember(loan.memberId()));
    }
}
