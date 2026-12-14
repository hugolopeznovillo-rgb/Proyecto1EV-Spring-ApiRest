package com.joyfe.music.controller;

import com.joyfe.music.dto.request.AlbumRequest;
import com.joyfe.music.dto.response.AlbumResponse;
import com.joyfe.music.dto.request.AlbumStatusChange;
import com.joyfe.music.model.AlbumStatus;
import com.joyfe.music.model.AlbumType;
import com.joyfe.music.service.AlbumService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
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

@RestController
@RequestMapping("/api/v1")
public class AlbumController {

    private final AlbumService albumService;

    public AlbumController(AlbumService albumService) {
        this.albumService = albumService;
    }

    @GetMapping("/albums")
    public List<AlbumResponse> findAll(@RequestParam(required = false) AlbumType type,
                                      @RequestParam(required = false) AlbumStatus status) {
        return albumService.findAll(type, status);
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

    @PutMapping("/albums/{id}")
    public AlbumResponse replace(@PathVariable long id, @RequestBody AlbumRequest request) {
        return albumService.replace(id, request);
    }

    @PatchMapping("/albums/{id}/status")
    public AlbumResponse changeStatus(@PathVariable long id, @RequestBody AlbumStatusChange request) {
        return albumService.changeStatus(id, request.status());
    }

    @DeleteMapping("/albums/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        albumService.delete(id);
    }
}
