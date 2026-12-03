package com.joyfe.library.dto;

import com.joyfe.library.model.LoanStatus;

// Cuerpo del PATCH: {"status": "RETURNED"} (diseño de 03.02)
public record LoanStatusChange(LoanStatus status) {
}
