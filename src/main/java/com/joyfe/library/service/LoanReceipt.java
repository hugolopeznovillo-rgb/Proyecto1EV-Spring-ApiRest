package com.joyfe.library.service;

import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

// Tiene estado: cada justificante debe ser un objeto nuevo (prototype).
@Component
@Scope("prototype")
public class LoanReceipt {

    private final List<String> lines = new ArrayList<>();

    public void addLine(String line) {
        lines.add(line);
    }

    public List<String> lines() {
        return List.copyOf(lines);
    }
}
