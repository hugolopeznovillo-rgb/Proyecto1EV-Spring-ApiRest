package com.joyfe.music.repository;

import com.joyfe.music.model.Artist;

import java.util.Optional;

public interface ArtistRepository extends Repository<Artist, Long> {

    long nextId();

    Optional<Artist> findByNameIgnoreCase(String name);
}
