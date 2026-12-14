package com.joyfe.music.repository.memory;

import com.joyfe.music.model.Album;
import com.joyfe.music.model.AlbumStatus;
import com.joyfe.music.model.AlbumType;
import com.joyfe.music.model.Artist;
import com.joyfe.music.model.MusicGenre;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryMusicRepositoryTests {

    @Test
    void artistLifecycleKeepsIdsAndFindsNamesIgnoringCaseAndOuterSpaces() {
        var repository = new InMemoryArtistRepository();
        long firstId = repository.nextId();
        long secondId = repository.nextId();
        var first = artist(firstId, "Radiohead");
        var second = artist(secondId, "Muse");
        repository.save(second);
        repository.save(first);

        assertEquals(List.of(first, second), repository.findAll());
        assertEquals(first, repository.findByNameIgnoreCase("  RADIOHEAD  ").orElseThrow());
        assertTrue(repository.findByNameIgnoreCase("Unknown").isEmpty());
        var updated = artist(firstId, "New name");
        repository.save(updated);
        assertEquals(2, repository.count());
        assertEquals(updated, repository.findById(firstId).orElseThrow());
        assertTrue(repository.findByNameIgnoreCase("Radiohead").isEmpty());
        assertTrue(repository.deleteById(firstId));
        assertFalse(repository.deleteById(firstId));
        assertTrue(repository.findById(firstId).isEmpty());
        assertEquals(secondId + 1, repository.nextId());
    }

    @Test
    void albumsAreScopedToTheirArtistAndCanBeReplacedAndDeleted() {
        var repository = new InMemoryAlbumRepository();
        var first = album(repository.nextId(), 1, "Origin");
        var second = album(repository.nextId(), 2, "Origin");
        var third = album(repository.nextId(), 1, "Other");
        repository.save(third);
        repository.save(second);
        repository.save(first);

        assertEquals(List.of(first, second, third), repository.findAll());
        assertEquals(List.of(first, third), repository.findByArtistId(1));
        assertTrue(repository.findByArtistId(99).isEmpty());
        assertEquals(second, repository.findByArtistIdAndTitleIgnoreCase(2, " ORIGIN ").orElseThrow());
        assertTrue(repository.findByArtistIdAndTitleIgnoreCase(2, "Other").isEmpty());
        var updated = album(first.id(), 2, "Renamed");
        repository.save(updated);
        assertEquals(3, repository.count());
        assertEquals(updated, repository.findById(first.id()).orElseThrow());
        assertEquals(List.of(third), repository.findByArtistId(1));
        assertTrue(repository.deleteById(first.id()));
        assertFalse(repository.deleteById(first.id()));
        assertTrue(repository.findById(first.id()).isEmpty());
        assertEquals(third.id() + 1, repository.nextId());
    }

    @Test
    void concurrentCreationGeneratesUniqueIdsWithoutLosingRecords() throws Exception {
        var artists = new InMemoryArtistRepository();
        var albums = new InMemoryAlbumRepository();
        List<Callable<Long>> tasks = IntStream.range(0, 500)
                .mapToObj(index -> (Callable<Long>) () -> {
                    long artistId = artists.nextId();
                    artists.save(artist(artistId, "Artist " + index));
                    long albumId = albums.nextId();
                    albums.save(album(albumId, artistId, "Album " + index));
                    return albumId;
                }).toList();

        try (var executor = Executors.newFixedThreadPool(8)) {
            for (var result : executor.invokeAll(tasks)) {
                assertTrue(result.get() > 0);
            }
        }
        assertEquals(500, artists.count());
        assertEquals(500, albums.count());
        assertEquals(500, artists.findAll().stream().map(Artist::id).distinct().count());
        assertEquals(500, albums.findAll().stream().map(Album::id).distinct().count());
        for (var album : albums.findAll()) {
            assertTrue(artists.findById(album.artistId()).isPresent());
        }
    }

    private Artist artist(long id, String name) {
        return new Artist(id, name, "UK", 1990, MusicGenre.ROCK, true);
    }

    private Album album(long id, long artistId, String title) {
        return new Album(id, artistId, title, LocalDate.of(2001, 1, 1),
                10, AlbumType.STUDIO, AlbumStatus.RELEASED);
    }
}
