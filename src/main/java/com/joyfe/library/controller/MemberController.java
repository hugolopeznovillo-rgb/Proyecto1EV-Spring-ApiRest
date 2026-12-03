package com.joyfe.library.controller;

import com.joyfe.library.dto.BookSummaryResponse;
import com.joyfe.library.dto.MemberRequest;
import com.joyfe.library.dto.MemberResponse;
import com.joyfe.library.dto.MemberSummaryResponse;
import com.joyfe.library.model.MembershipType;
import com.joyfe.library.service.MemberService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/members")
public class MemberController {

    private final MemberService memberService;

    public MemberController(MemberService memberService) {
        this.memberService = memberService;
    }

    @GetMapping
    public List<MemberSummaryResponse> findAll(@RequestParam(required = false) MembershipType type) {
        return memberService.findAll(type);
    }

    @GetMapping("/me")
    public MemberResponse me(@RequestHeader("X-Member-Id") String memberId) {
        return memberService.findById(memberId);
    }

    @GetMapping("/{id}")
    public MemberResponse findById(@PathVariable String id) {
        return memberService.findById(id);
    }

    @GetMapping("/{id}/loans")
    public List<BookSummaryResponse> loans(@PathVariable String id) {
        return memberService.loansOf(id);
    }

    @PostMapping
    public ResponseEntity<MemberResponse> create(@RequestBody MemberRequest request) {
        MemberResponse created = memberService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String id) {
        memberService.delete(id);
    }
}
