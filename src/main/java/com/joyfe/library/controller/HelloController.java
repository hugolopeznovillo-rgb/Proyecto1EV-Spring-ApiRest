package com.joyfe.library.controller;

import com.joyfe.library.config.LibraryProperties;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloController {

    private final LibraryProperties properties;

    public HelloController(LibraryProperties properties) {
        this.properties = properties;
    }

    // GET /api/v1/hello?name=Ana  (name es opcional: si no viene, vale "lector")
    @GetMapping("/api/v1/hello")
    public String hello(@RequestParam(defaultValue = "lector") String name,
                        @RequestHeader(name = "User-Agent", defaultValue = "desconocido") String userAgent) {
        return "Hola, " + name + ". Bienvenido a " + properties.name() + " (cliente: " + userAgent + ")";
    }
}
