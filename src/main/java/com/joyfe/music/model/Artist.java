package com.joyfe.music.model;

public record Artist(
        long id,
        String name,
        String country,
        int debutYear,
        MusicGenre genre,
        boolean active
) {
}
