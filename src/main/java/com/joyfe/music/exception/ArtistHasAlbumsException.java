package com.joyfe.music.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class ArtistHasAlbumsException extends MusicException {

    public ArtistHasAlbumsException(long artistId) {
        super("No se puede eliminar el artista con id " + artistId + " porque tiene álbumes");
    }
}
