package com.joyfe.music.repository.memory;

import com.joyfe.music.model.Album;
import com.joyfe.music.repository.AlbumRepository;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class InMemoryAlbumRepository implements AlbumRepository {

    private final Map<Long, Album> albums = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong();

    @Override
    public long nextId() {
        return sequence.incrementAndGet();
    }

    @Override
    public Album save(Album album) {
        albums.put(album.id(), album);
        return album;
    }

    @Override
    public Optional<Album> findById(Long id) {
        return Optional.ofNullable(albums.get(id));
    }

    @Override
    public List<Album> findAll() {
        return albums.values().stream()
                .sorted(Comparator.comparingLong(Album::id))
                .toList();
    }

    @Override
    public List<Album> findByArtistId(long artistId) {
        return albums.values().stream()
                .filter(album -> album.artistId() == artistId)
                .sorted(Comparator.comparingLong(Album::id))
                .toList();
    }

    @Override
    public Optional<Album> findByArtistIdAndTitleIgnoreCase(long artistId, String title) {
        return albums.values().stream()
                .filter(album -> album.artistId() == artistId)
                .filter(album -> album.title().strip().equalsIgnoreCase(title.strip()))
                .findFirst();
    }

    @Override
    public boolean deleteById(Long id) {
        return albums.remove(id) != null;
    }

    @Override
    public int count() {
        return albums.size();
    }
}
