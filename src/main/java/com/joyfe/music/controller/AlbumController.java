package com.joyfe.music.controller;

import com.joyfe.music.dto.AlbumRequest;
import com.joyfe.music.dto.AlbumResponse;
import com.joyfe.music.model.AlbumType;
import com.joyfe.music.service.AlbumService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class AlbumController {

    private final AlbumService albumService;

    public AlbumController(AlbumService albumService) {
        this.albumService = albumService;
    }

    @GetMapping("/albums")
    public List<AlbumResponse> findAll(@RequestParam(required = false) AlbumType type) {
        return albumService.findAll(type);
    }

    @GetMapping("/albums/{id}")
    public AlbumResponse findById(@PathVariable long id) {
        return albumService.findById(id);
    }

    @GetMapping("/artists/{id}/albums")
    public List<AlbumResponse> findByArtistId(@PathVariable long id) {
        return albumService.findByArtistId(id);
    }

    @PostMapping("/albums")
    public ResponseEntity<AlbumResponse> create(@RequestBody AlbumRequest request) {
        AlbumResponse created = albumService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequestUri()
                .pathSegment("{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @DeleteMapping("/albums/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        albumService.delete(id);
    }
}
