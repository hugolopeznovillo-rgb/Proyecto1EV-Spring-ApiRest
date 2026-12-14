package com.joyfe.music.dto.response;

import com.joyfe.music.model.AlbumStatus;
import com.joyfe.music.model.AlbumType;
import java.time.LocalDate;

public record AlbumResponse(
        long id,
        long artistId,
        String artistName,
        String title,
        LocalDate releaseDate,
        int trackCount,
        AlbumType type,
        AlbumStatus status
) {
}
