package com.joyfe.library.model;

// Enum con un campo: cada constante guarda su nombre para mostrar.
public enum Genre {
    NOVEL("Novela"),
    ESSAY("Ensayo"),
    POETRY("Poesía"),
    COMIC("Cómic");

    private final String label;

    Genre(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
