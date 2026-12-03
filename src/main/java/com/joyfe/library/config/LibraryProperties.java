package com.joyfe.library.config;

import com.joyfe.library.model.MembershipType;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.Map;

// library.memberships.student.max-loans -> memberships().get(STUDENT).maxLoans()
@ConfigurationProperties(prefix = "library")
public record LibraryProperties(
        String name,
        Map<MembershipType, MembershipRules> memberships,
        Fines fines) {

    public record MembershipRules(int maxLoans, int loanDays, int fineCentsPerDay) {
    }

    public record Fines(int maxCents) {
    }

    public MembershipRules rulesFor(MembershipType type) {
        MembershipRules rules = memberships.get(type);
        if (rules == null) {
            throw new IllegalStateException("Falta library.memberships." + type.name().toLowerCase() + " en la configuración");
        }
        return rules;
    }
}
