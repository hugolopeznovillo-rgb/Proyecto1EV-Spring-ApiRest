package com.joyfe.music.dto.request;

import com.joyfe.music.model.MusicGenre;

public record ArtistRequest(
        String name,
        String country,
        Integer debutYear,
        MusicGenre genre,
        Boolean active
) {
}
