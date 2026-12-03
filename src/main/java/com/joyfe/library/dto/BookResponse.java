package com.joyfe.library.dto;

import com.joyfe.library.model.Genre;

// Representación de un libro en el detalle. Es el contrato del API: lo que el cliente ve.
public record BookResponse(
        String isbn,
        String title,
        String author,
        Genre genre,
        String genreLabel,      // "Novela": así el cliente no tiene que traducir NOVEL
        int availableCopies,
        boolean available) {
}
