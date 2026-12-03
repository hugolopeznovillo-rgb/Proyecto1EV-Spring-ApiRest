package com.joyfe.library.exception;

// Excepción base del dominio. Es unchecked (hereda de RuntimeException),
// como todas las que usaremos en Spring (07.04).
public abstract class LibraryException extends RuntimeException {

    protected LibraryException(String message) {
        super(message);
    }
}
