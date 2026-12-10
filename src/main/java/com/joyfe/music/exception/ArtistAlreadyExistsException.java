package com.joyfe.music.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class ArtistAlreadyExistsException extends MusicException {

    public ArtistAlreadyExistsException(String name) {
        super("Ya existe un artista con el nombre " + name);
    }
}
