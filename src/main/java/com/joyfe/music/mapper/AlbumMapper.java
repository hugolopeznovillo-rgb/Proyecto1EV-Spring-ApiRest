package com.joyfe.music.mapper;

import com.joyfe.music.dto.request.AlbumRequest;
import com.joyfe.music.dto.response.AlbumResponse;
import com.joyfe.music.model.Album;
import com.joyfe.music.model.Artist;
import org.springframework.stereotype.Component;

@Component
public class AlbumMapper {

    public Album toEntity(long id, AlbumRequest request) {
        return new Album(
                id,
                request.artistId(),
                request.title(),
                request.releaseDate(),
                request.trackCount(),
                request.type(),
                request.status());
    }

    public AlbumResponse toResponse(Album album, Artist artist) {
        return new AlbumResponse(
                album.id(),
                album.artistId(),
                artist.name(),
                album.title(),
                album.releaseDate(),
                album.trackCount(),
                album.type(),
                album.status());
    }
}
