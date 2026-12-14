package com.joyfe.music.dto.request;

import com.joyfe.music.model.AlbumStatus;
import com.joyfe.music.model.AlbumType;
import java.time.LocalDate;

public record AlbumRequest(
        Long artistId,
        String title,
        LocalDate releaseDate,
        Integer trackCount,
        AlbumType type,
        AlbumStatus status
) {
}
