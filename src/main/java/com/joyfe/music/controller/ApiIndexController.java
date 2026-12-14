package com.joyfe.music.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ApiIndexController {

    @GetMapping({"/api/v1", "/api/v1/"})
    public String index() {
        return "redirect:/api/v1/artists";
    }
}
