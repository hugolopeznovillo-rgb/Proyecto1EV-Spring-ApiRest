package com.joyfe.music.repository.memory;

import com.joyfe.music.model.Artist;
import com.joyfe.music.repository.ArtistRepository;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class InMemoryArtistRepository implements ArtistRepository {

    private final Map<Long, Artist> artists = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong();

    @Override
    public long nextId() {
        return sequence.incrementAndGet();
    }

    @Override
    public Artist save(Artist artist) {
        artists.put(artist.id(), artist);
        return artist;
    }

    @Override
    public Optional<Artist> findById(Long id) {
        return Optional.ofNullable(artists.get(id));
    }

    @Override
    public List<Artist> findAll() {
        return artists.values().stream()
                .sorted(Comparator.comparingLong(Artist::id))
                .toList();
    }

    @Override
    public Optional<Artist> findByNameIgnoreCase(String name) {
        return artists.values().stream()
                .filter(artist -> artist.name().strip().equalsIgnoreCase(name.strip()))
                .findFirst();
    }

    @Override
    public boolean deleteById(Long id) {
        return artists.remove(id) != null;
    }

    @Override
    public int count() {
        return artists.size();
    }
}
