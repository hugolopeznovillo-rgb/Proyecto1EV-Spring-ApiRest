package com.joyfe.library.service;

import com.joyfe.library.model.MembershipType;

// Cómo se calcula la multa por devolver tarde. Hay dos políticas.
public interface FinePolicy {

    int fineCents(MembershipType type, long daysLate);
}
