package com.joyfe.library.dto;

import com.joyfe.library.model.MembershipType;

// Alta de socio: el id no viene en la petición, lo asigna el servidor.
public record MemberRequest(String name, String email, MembershipType type) {
}
