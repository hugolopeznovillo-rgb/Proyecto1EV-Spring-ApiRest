package com.joyfe.library.service;

import com.joyfe.library.config.LibraryProperties;
import com.joyfe.library.model.MembershipType;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

// Vuelve a ser @Component: el tope y los céntimos por día salen de la configuración.
@Component
@Primary
public class StandardFinePolicy implements FinePolicy {

    private final LibraryProperties properties;

    public StandardFinePolicy(LibraryProperties properties) {
        this.properties = properties;
    }

    @Override
    public int fineCents(MembershipType type, long daysLate) {
        long fine = Math.max(0, daysLate) * properties.rulesFor(type).fineCentsPerDay();
        return (int) Math.min(fine, properties.fines().maxCents());
    }
}
