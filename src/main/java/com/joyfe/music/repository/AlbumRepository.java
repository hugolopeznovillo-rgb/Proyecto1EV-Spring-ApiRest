package com.joyfe.music.repository;

import com.joyfe.music.model.Album;

import java.util.List;
import java.util.Optional;

public interface AlbumRepository extends Repository<Album, Long> {

    long nextId();

    List<Album> findByArtistId(long artistId);

    Optional<Album> findByArtistIdAndTitleIgnoreCase(long artistId, String title);
}
