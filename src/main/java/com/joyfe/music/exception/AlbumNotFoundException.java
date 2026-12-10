package com.joyfe.music.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class AlbumNotFoundException extends MusicException {

    public AlbumNotFoundException(long albumId) {
        super("No existe un álbum con id " + albumId);
    }
}
