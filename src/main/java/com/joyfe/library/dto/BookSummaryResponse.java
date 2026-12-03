package com.joyfe.library.dto;

// Representación de un libro en los listados: lo justo para mostrar una lista (03.01).
public record BookSummaryResponse(String isbn, String title, boolean available) {
}
