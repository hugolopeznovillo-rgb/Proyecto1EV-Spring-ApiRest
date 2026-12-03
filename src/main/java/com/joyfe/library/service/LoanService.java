package com.joyfe.library.service;

import com.joyfe.library.config.LibraryProperties;
import com.joyfe.library.exception.BookNotFoundException;
import com.joyfe.library.exception.LoanLimitExceededException;
import com.joyfe.library.exception.MemberNotFoundException;
import com.joyfe.library.exception.NoCopiesAvailableException;
import com.joyfe.library.model.Book;
import com.joyfe.library.model.Loan;
import com.joyfe.library.model.Member;
import com.joyfe.library.repository.BookRepository;
import com.joyfe.library.repository.LoanRepository;
import com.joyfe.library.repository.MemberRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

// Reglas de los préstamos. Ya no guarda nada: el mapa activeLoans de 05 pasa a LoanRepository.
@Service
public class LoanService {

    private static final Logger log = LoggerFactory.getLogger(LoanService.class);

    private final BookRepository bookRepository;
    private final MemberRepository memberRepository;
    private final LoanRepository loanRepository;
    private final LibraryProperties properties;

    public LoanService(BookRepository bookRepository, MemberRepository memberRepository,
                       LoanRepository loanRepository, LibraryProperties properties) {
        this.bookRepository = bookRepository;
        this.memberRepository = memberRepository;
        this.loanRepository = loanRepository;
        this.properties = properties;
    }

    public Book findBook(String isbn) {
        return bookRepository.findById(isbn)
                .orElseThrow(() -> new BookNotFoundException(isbn));
    }

    public Member findMember(String memberId) {
        return memberRepository.findById(memberId)
                .orElseThrow(() -> new MemberNotFoundException(memberId));
    }

    // ISBN de los libros que el socio tiene prestados ahora
    public List<String> loansOf(String memberId) {
        findMember(memberId);   // comprueba que existe
        return loanRepository.findActiveByMember(memberId).stream()
                .map(Loan::isbn)
                .toList();
    }

    // Comprueba las reglas y saca el ejemplar. El préstamo lo registra LoanDesk.
    public Book lend(String isbn, String memberId) {
        log.debug("Solicitud de préstamo: isbn={}, socio={}", isbn, memberId);
        Member member = findMember(memberId);
        Book book = findBook(isbn);
        int current = loanRepository.findActiveByMember(memberId).size();
        int maxLoans = properties.rulesFor(member.type()).maxLoans();
        if (current >= maxLoans) {
            log.warn("Préstamo rechazado: {} ya tiene {} de {} préstamos", memberId, current, maxLoans);
            throw new LoanLimitExceededException(memberId, maxLoans);
        }
        if (!book.isAvailable()) {
            log.warn("Préstamo rechazado: no quedan ejemplares de «{}»", book.getTitle());
            throw new NoCopiesAvailableException(book.getTitle());
        }
        book.lendCopy();
        return book;
    }
}
