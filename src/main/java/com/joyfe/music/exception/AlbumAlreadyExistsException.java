package com.joyfe.music.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class AlbumAlreadyExistsException extends MusicException {

    public AlbumAlreadyExistsException(long artistId, String title) {
        super("El artista con id " + artistId + " ya tiene un álbum con el título " + title);
    }
}
