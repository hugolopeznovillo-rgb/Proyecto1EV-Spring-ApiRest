package com.joyfe.music.controller;

import com.joyfe.music.dto.request.ArtistRequest;
import com.joyfe.music.dto.response.ArtistResponse;
import com.joyfe.music.dto.response.ArtistStatsResponse;
import com.joyfe.music.service.ArtistService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/artists")
public class ArtistController {

    private final ArtistService artistService;

    public ArtistController(ArtistService artistService) {
        this.artistService = artistService;
    }

    @GetMapping
    public List<ArtistResponse> findAll() {
        return artistService.findAll();
    }

    @GetMapping("/{id}")
    public ArtistResponse findById(@PathVariable long id) {
        return artistService.findById(id);
    }

    @GetMapping("/{id}/stats")
    public ArtistStatsResponse stats(@PathVariable long id) {
        return artistService.stats(id);
    }

    @PostMapping
    public ResponseEntity<ArtistResponse> create(@RequestBody ArtistRequest request) {
        ArtistResponse created = artistService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequestUri()
                .pathSegment("{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    public ArtistResponse replace(@PathVariable long id, @RequestBody ArtistRequest request) {
        return artistService.replace(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        artistService.delete(id);
    }
}
