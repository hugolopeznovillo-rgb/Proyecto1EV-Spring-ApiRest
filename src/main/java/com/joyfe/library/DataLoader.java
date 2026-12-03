package com.joyfe.library;

import com.joyfe.library.repository.BookRepository;
import com.joyfe.library.repository.MemberRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

// Carga los datos de ejemplo al arrancar, mientras no tengamos base de datos (09.06).
@Component
public class DataLoader implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataLoader.class);

    private final BookRepository books;
    private final MemberRepository members;

    public DataLoader(BookRepository books, MemberRepository members) {
        this.books = books;
        this.members = members;
    }

    @Override
    public void run(ApplicationArguments args) {
        SampleData.load(books, members);
        log.info("Datos de ejemplo cargados: {} libros y {} socios", books.count(), members.count());
    }
}
