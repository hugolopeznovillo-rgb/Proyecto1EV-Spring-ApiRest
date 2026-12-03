package com.joyfe.library.controller;

import com.joyfe.library.dto.LoanRequest;
import com.joyfe.library.dto.LoanResponse;
import com.joyfe.library.dto.LoanStatusChange;
import com.joyfe.library.model.LoanStatus;
import com.joyfe.library.service.LoanDesk;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/loans")
public class LoanController {

    private final LoanDesk loanDesk;

    public LoanController(LoanDesk loanDesk) {
        this.loanDesk = loanDesk;
    }

    // Ahora el préstamo tiene id: 201 con Location
    @PostMapping
    public ResponseEntity<LoanResponse> create(@RequestBody LoanRequest request) {
        LoanResponse created = loanDesk.checkout(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping("/{id}")
    public LoanResponse findById(@PathVariable Long id) {
        return loanDesk.findById(id);
    }

    // PATCH /api/v1/loans/1  {"status": "RETURNED"}: el cliente solo puede pedir la devolución
    @PatchMapping("/{id}")
    public ResponseEntity<LoanResponse> changeStatus(@PathVariable Long id, @RequestBody LoanStatusChange change) {
        if (change.status() != LoanStatus.RETURNED) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(loanDesk.returnLoan(id));
    }
}
