package com.joyfe.library.repository;

import com.joyfe.library.model.Loan;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class InMemoryLoanRepository implements LoanRepository {

    private final Map<Long, Loan> loans = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong();

    @Override
    public Long nextId() {
        return sequence.incrementAndGet();
    }

    @Override
    public Loan save(Loan loan) {
        loans.put(loan.id(), loan);
        return loan;
    }

    @Override
    public Optional<Loan> findById(Long id) {
        return Optional.ofNullable(loans.get(id));
    }

    @Override
    public List<Loan> findAll() {
        return loans.values().stream()
                .sorted(Comparator.comparing(Loan::id))
                .toList();
    }

    @Override
    public boolean deleteById(Long id) {
        return loans.remove(id) != null;
    }

    @Override
    public int count() {
        return loans.size();
    }

    @Override
    public List<Loan> findActiveByMember(String memberId) {
        return findAll().stream()
                .filter(loan -> loan.memberId().equals(memberId))
                .filter(Loan::isActive)
                .toList();
    }
}
