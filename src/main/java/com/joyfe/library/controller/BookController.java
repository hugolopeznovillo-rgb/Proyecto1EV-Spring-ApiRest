package com.joyfe.library.controller;

import com.joyfe.library.dto.BookRequest;
import com.joyfe.library.dto.BookResponse;
import com.joyfe.library.dto.BookSummaryResponse;
import com.joyfe.library.model.Genre;
import com.joyfe.library.service.BookService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

// Solo HTTP: lee la petición, llama al servicio y construye la respuesta.
// Ya no conoce el repositorio ni el mapper.
@RestController
@RequestMapping("/api/v1/books")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping
    public ResponseEntity<List<BookSummaryResponse>> findAll(@RequestParam(required = false) Genre genre,
                                                             @RequestParam(required = false) Boolean available) {
        List<BookSummaryResponse> books = bookService.findAll(genre, available);
        return ResponseEntity.ok()
                .header("X-Total-Count", String.valueOf(books.size()))
                .body(books);
    }

    // Si no existe, el servicio lanza BookNotFoundException y Spring responde 404
    @GetMapping("/{isbn}")
    public BookResponse findByIsbn(@PathVariable String isbn) {
        return bookService.findByIsbn(isbn);
    }

    @PostMapping
    public ResponseEntity<BookResponse> create(@RequestBody BookRequest request) {
        BookResponse created = bookService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{isbn}")
                .buildAndExpand(created.isbn())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    // Que el ISBN de la ruta y el del cuerpo coincidan es una comprobación de la petición: es del controller
    @PutMapping("/{isbn}")
    public ResponseEntity<BookResponse> replace(@PathVariable String isbn, @RequestBody BookRequest request) {
        if (!isbn.equals(request.isbn())) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(bookService.replace(isbn, request));
    }

    // Sin ResponseEntity: @ResponseStatus fija el código cuando el método termina bien
    @DeleteMapping("/{isbn}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String isbn) {
        bookService.delete(isbn);
    }
}
