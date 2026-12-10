package com.joyfe.music.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class ArtistNotFoundException extends MusicException {

    public ArtistNotFoundException(long artistId) {
        super("No existe un artista con id " + artistId);
    }
}
