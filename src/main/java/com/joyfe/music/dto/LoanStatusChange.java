package com.joyfe.music.dto;

import com.joyfe.music.model.LoanStatus;

// Cuerpo del PATCH: {"status": "RETURNED"} (diseño de 03.02)
public record LoanStatusChange(LoanStatus status) {
}
