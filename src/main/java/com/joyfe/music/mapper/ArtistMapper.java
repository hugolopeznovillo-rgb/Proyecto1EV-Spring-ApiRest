package com.joyfe.music.mapper;

import com.joyfe.music.dto.request.ArtistRequest;
import com.joyfe.music.dto.response.ArtistResponse;
import com.joyfe.music.model.Artist;
import org.springframework.stereotype.Component;

@Component
public class ArtistMapper {

    public Artist toEntity(long id, ArtistRequest request) {
        return new Artist(
                id,
                request.name(),
                request.country(),
                request.debutYear(),
                request.genre(),
                request.active());
    }

    public ArtistResponse toResponse(Artist artist) {
        return new ArtistResponse(
                artist.id(),
                artist.name(),
                artist.country(),
                artist.debutYear(),
                artist.genre(),
                artist.active());
    }
}
