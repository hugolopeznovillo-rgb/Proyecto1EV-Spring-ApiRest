package com.joyfe.library.model;

import java.util.Objects;

// Clase "clásica": estado privado, constructor que valida, getters y
// equals/hashCode/toString. Java no tiene propiedades como C#.
public class Book {

    private final String isbn;      // final: no cambia tras el constructor
    private final String title;
    private final String author;
    private final Genre genre;
    private int availableCopies;   // este sí cambia: préstamos y devoluciones

    public Book(String isbn, String title, String author, Genre genre, int availableCopies) {
        if (isbn == null || !isbn.matches("\\d{13}")) {
            throw new IllegalArgumentException("El ISBN debe tener 13 dígitos: " + isbn);
        }
        if (availableCopies < 0) {
            throw new IllegalArgumentException("Los ejemplares no pueden ser negativos");
        }
        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.genre = genre;
        this.availableCopies = availableCopies;
    }

    public String getIsbn() {
        return isbn;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public Genre getGenre() {
        return genre;
    }

    public int getAvailableCopies() {
        return availableCopies;
    }

    public boolean isAvailable() {
        return availableCopies > 0;
    }

    // Comportamiento en lugar de un setter: el objeto protege sus reglas
    public void lendCopy() {
        if (availableCopies == 0) {
            throw new IllegalStateException("No quedan ejemplares de " + title);
        }
        availableCopies--;
    }

    public void returnCopy() {
        availableCopies++;
    }

    // Dos libros son iguales si tienen el mismo ISBN
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Book other)) {
            return false;
        }
        return isbn.equals(other.isbn);
    }

    @Override
    public int hashCode() {
        return Objects.hash(isbn);
    }

    @Override
    public String toString() {
        return "Book[isbn=" + isbn + ", title=" + title + ", copies=" + availableCopies + "]";
    }
}
