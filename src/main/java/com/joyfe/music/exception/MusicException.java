package com.joyfe.music.exception;

public abstract class MusicException extends RuntimeException {

    protected MusicException(String message) {
        super(message);
    }
}
