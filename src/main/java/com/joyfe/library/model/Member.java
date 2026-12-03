package com.joyfe.library.model;

// Record: clase inmutable con constructor, accesores, equals, hashCode y
// toString generados. El constructor compacto valida los datos.
public record Member(String id, String name, String email, MembershipType type) {

    public Member {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("El socio necesita un id");
        }
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("Email no válido: " + email);
        }
        name = name.strip();   // se puede normalizar antes de asignar
    }

    // Los records pueden tener métodos propios
    public String displayName() {
        return name + " (" + type + ")";
    }
}
