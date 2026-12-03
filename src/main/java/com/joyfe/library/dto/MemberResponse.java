package com.joyfe.library.dto;

import com.joyfe.library.model.MembershipType;

public record MemberResponse(String id, String name, String email, MembershipType type) {
}
