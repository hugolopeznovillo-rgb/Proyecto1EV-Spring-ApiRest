package com.joyfe.music.dto.response;

import com.joyfe.music.model.MusicGenre;

public record ArtistResponse(
        long id,
        String name,
        String country,
        int debutYear,
        MusicGenre genre,
        boolean active
) {
}
