package com.joyfe.music.dto;

import com.joyfe.music.model.MembershipType;

public record MemberResponse(String id, String name, String email, MembershipType type) {
}
