package com.joyfe.music.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class InvalidMusicDataException extends MusicException {

    public InvalidMusicDataException(String message) {
        super(message);
    }
}
