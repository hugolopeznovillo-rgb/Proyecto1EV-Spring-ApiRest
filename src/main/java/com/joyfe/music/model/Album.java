package com.joyfe.music.model;

import java.time.LocalDate;

public record Album(
        long id,
        long artistId,
        String title,
        LocalDate releaseDate,
        int trackCount,
        AlbumType type,
        AlbumStatus status
) {
}
