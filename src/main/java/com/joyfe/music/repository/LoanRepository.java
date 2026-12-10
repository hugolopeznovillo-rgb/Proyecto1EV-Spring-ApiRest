package com.joyfe.music.repository;

import com.joyfe.music.model.Loan;

import java.util.List;

public interface LoanRepository extends Repository<Loan, Long> {

    Long nextId();

    List<Loan> findActiveByMember(String memberId);
}
