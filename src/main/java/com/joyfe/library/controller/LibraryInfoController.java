package com.joyfe.library.controller;

import com.joyfe.library.config.LibraryProperties;
import com.joyfe.library.repository.BookRepository;
import com.joyfe.library.repository.MemberRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class LibraryInfoController {

    // Lo que devuelve el endpoint. Jackson convierte cada componente del record en un campo JSON.
    public record LibraryInfo(String name, int books, int members) {
    }

    private final LibraryProperties properties;
    private final BookRepository bookRepository;
    private final MemberRepository memberRepository;

    public LibraryInfoController(LibraryProperties properties, BookRepository bookRepository,
                                 MemberRepository memberRepository) {
        this.properties = properties;
        this.bookRepository = bookRepository;
        this.memberRepository = memberRepository;
    }

    @GetMapping("/api/v1/library")
    public LibraryInfo info() {
        return new LibraryInfo(properties.name(), bookRepository.count(), memberRepository.count());
    }
}
