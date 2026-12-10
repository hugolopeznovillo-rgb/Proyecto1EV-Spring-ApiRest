package com.joyfe.music.service;

import com.joyfe.music.dto.BookSummaryResponse;
import com.joyfe.music.dto.MemberRequest;
import com.joyfe.music.dto.MemberResponse;
import com.joyfe.music.dto.MemberSummaryResponse;
import com.joyfe.music.exception.MemberHasLoansException;
import com.joyfe.music.exception.MemberNotFoundException;
import com.joyfe.music.mapper.BookMapper;
import com.joyfe.music.mapper.MemberMapper;
import com.joyfe.music.model.Member;
import com.joyfe.music.model.MembershipType;
import com.joyfe.music.repository.MemberRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MemberService {

    private final MemberRepository memberRepository;
    private final LoanService loanService;   // un servicio puede usar otro servicio
    private final MemberMapper memberMapper;
    private final BookMapper bookMapper;

    public MemberService(MemberRepository memberRepository, LoanService loanService,
                         MemberMapper memberMapper, BookMapper bookMapper) {
        this.memberRepository = memberRepository;
        this.loanService = loanService;
        this.memberMapper = memberMapper;
        this.bookMapper = bookMapper;
    }

    public List<MemberSummaryResponse> findAll(MembershipType type) {
        return memberRepository.findAll().stream()
                .filter(member -> type == null || member.type() == type)
                .map(memberMapper::toSummary)
                .toList();
    }

    public MemberResponse findById(String id) {
        return memberMapper.toResponse(getMember(id));
    }

    public List<BookSummaryResponse> loansOf(String id) {
        return loanService.loansOf(id).stream()   // loansOf lanza MemberNotFoundException si no existe
                .map(loanService::findBook)
                .map(bookMapper::toSummary)
                .toList();
    }

    public MemberResponse create(MemberRequest request) {
        Member saved = memberRepository.save(memberMapper.toEntity(memberRepository.nextId(), request));
        return memberMapper.toResponse(saved);
    }

    public void delete(String id) {
        getMember(id);
        int loans = loanService.loansOf(id).size();
        if (loans > 0) {
            throw new MemberHasLoansException(id, loans);
        }
        memberRepository.deleteById(id);
    }

    private Member getMember(String id) {
        return memberRepository.findById(id)
                .orElseThrow(() -> new MemberNotFoundException(id));
    }
}
