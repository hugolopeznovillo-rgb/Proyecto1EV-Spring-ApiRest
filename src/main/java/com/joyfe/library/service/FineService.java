package com.joyfe.library.service;

import com.joyfe.library.exception.MemberNotFoundException;
import com.joyfe.library.model.Member;
import com.joyfe.library.repository.MemberRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

// Recibe las dos políticas: la @Primary sin indicar nada y la de amnistía con @Qualifier.
@Service
public class FineService {

    private static final Logger log = LoggerFactory.getLogger(FineService.class);

    private final MemberRepository memberRepository;
    private final FinePolicy standardPolicy;
    private final FinePolicy amnestyPolicy;

    public FineService(MemberRepository memberRepository,
                       FinePolicy standardPolicy,
                       @Qualifier("amnestyFinePolicy") FinePolicy amnestyPolicy) {
        this.memberRepository = memberRepository;
        this.standardPolicy = standardPolicy;
        this.amnestyPolicy = amnestyPolicy;
    }

    public int fineCents(String memberId, long daysLate, boolean amnestyWeek) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new MemberNotFoundException(memberId));
        FinePolicy policy = amnestyWeek ? amnestyPolicy : standardPolicy;
        int fine = policy.fineCents(member.type(), daysLate);
        log.debug("Multa de {} ({}): {} días de retraso -> {} céntimos", memberId, member.type(), daysLate, fine);
        if (fine > 0) {
            log.info("Multa de {} céntimos para {}", fine, memberId);
        }
        return fine;
    }
}
