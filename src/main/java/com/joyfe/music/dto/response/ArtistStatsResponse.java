package com.joyfe.music.dto.response;

import com.joyfe.music.model.AlbumType;

import java.util.Map;

public record ArtistStatsResponse(
        long artistId,
        String artistName,
        int totalAlbums,
        long totalTracks,
        long releasedAlbums,
        Map<AlbumType, Long> albumsByType
) {
}
