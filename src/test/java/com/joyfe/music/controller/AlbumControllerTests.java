package com.joyfe.music.controller;

import com.joyfe.music.mapper.AlbumMapper;
import com.joyfe.music.mapper.ArtistMapper;
import com.joyfe.music.model.Artist;
import com.joyfe.music.model.MusicGenre;
import com.joyfe.music.repository.InMemoryAlbumRepository;
import com.joyfe.music.repository.InMemoryArtistRepository;
import com.joyfe.music.service.AlbumService;
import com.joyfe.music.service.ArtistService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AlbumControllerTests {

    private static final String ALBUMS = "/api/v1/albums";
    private static final String ARTISTS = "/api/v1/artists";
    private static final String REQUEST = """
            {"artistId":1,"title":" Disco ","releaseDate":"2020-05-01","trackCount":7,"type":"STUDIO","status":"RELEASED"}
            """;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        var albums = new InMemoryAlbumRepository();
        var artists = new InMemoryArtistRepository();
        artists.save(new Artist(artists.nextId(), "Artista Trap", "España", 2015, MusicGenre.TRAP, true));
        artists.save(new Artist(artists.nextId(), "Otro artista", "España", 2015, MusicGenre.TRAP, true));
        var clock = Clock.fixed(Instant.parse("2026-01-01T00:00:00Z"), ZoneOffset.UTC);
        var albumController = new AlbumController(new AlbumService(albums, artists, new AlbumMapper(), clock));
        var artistController = new ArtistController(new ArtistService(artists, albums, new ArtistMapper(), clock));
        mvc = MockMvcBuilders.standaloneSetup(albumController, artistController).build();
    }

    @Test
    void createsReadsAndDeletesAnAlbum() throws Exception {
        create(REQUEST).andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost" + ALBUMS + "/1"))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Disco"))
                .andExpect(jsonPath("$.artistId").value(1))
                .andExpect(jsonPath("$.artistName").value("Artista Trap"));
        mvc.perform(get(ALBUMS + "/1")).andExpect(status().isOk())
                .andExpect(jsonPath("$.releaseDate").value("2020-05-01"));
        mvc.perform(get(ARTISTS + "/1/albums")).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].artistName").value("Artista Trap"));
        mvc.perform(get(ARTISTS + "/2/albums")).andExpect(status().isOk()).andExpect(content().json("[]"));
        mvc.perform(delete(ARTISTS + "/1")).andExpect(status().isConflict());
        mvc.perform(delete(ALBUMS + "/1")).andExpect(status().isNoContent()).andExpect(content().string(""));
        mvc.perform(get(ALBUMS + "/1")).andExpect(status().isNotFound());
        mvc.perform(delete(ARTISTS + "/1")).andExpect(status().isNoContent());
    }

    @Test
    void filtersByTypeWhenProvided() throws Exception {
        create(REQUEST).andExpect(status().isCreated());
        create(REQUEST.replace(" Disco ", "Directo").replace("STUDIO", "LIVE"))
                .andExpect(status().isCreated());

        mvc.perform(get(ALBUMS)).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(2));
        mvc.perform(get(ALBUMS).param("type", "LIVE")).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].title").value("Directo"));
        mvc.perform(get(ALBUMS).param("type", "EP")).andExpect(status().isOk()).andExpect(content().json("[]"));
        mvc.perform(get(ALBUMS).param("type", "UNKNOWN")).andExpect(status().isBadRequest());
    }

    @Test
    void reportsMissingResourcesAndChecksTitleUniquenessPerArtist() throws Exception {
        mvc.perform(get(ALBUMS + "/99")).andExpect(status().isNotFound());
        mvc.perform(delete(ALBUMS + "/99")).andExpect(status().isNotFound());
        mvc.perform(get(ARTISTS + "/99/albums")).andExpect(status().isNotFound());
        create(REQUEST.replace("\"artistId\":1", "\"artistId\":99")).andExpect(status().isNotFound());

        create(REQUEST).andExpect(status().isCreated());
        create(REQUEST.replace(" Disco ", "disco")).andExpect(status().isConflict());
        create(REQUEST.replace("\"artistId\":1", "\"artistId\":2")).andExpect(status().isCreated());
    }

    @ParameterizedTest
    @CsvSource({
            "'\"artistId\":1', '\"artistId\":null'",
            "'\"trackCount\":7', '\"trackCount\":0'",
            "'\"trackCount\":7', '\"trackCount\":null'",
            "' Disco ', '   '",
            "2020-05-01, 2014-12-31", "2020-05-01, 2026-01-02",
            "'\"2020-05-01\"', null", "'\"RELEASED\"', null", "'\"STUDIO\"', null"
    })
    void rejectsInvalidAlbumData(String original, String replacement) throws Exception {
        create(REQUEST.replace(original, replacement)).andExpect(status().isBadRequest());
    }

    @Test
    void allowsAPlannedReleaseDateForDrafts() throws Exception {
        create(REQUEST.replace("2020-05-01", "2026-01-02").replace("RELEASED", "DRAFT"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("DRAFT"));
    }

    @Test
    void concurrentCreateAndArtistDeleteCannotLeaveAnOrphanAlbum() throws Exception {
        var start = new CountDownLatch(1);
        try (var executor = Executors.newFixedThreadPool(2)) {
            var createStatus = executor.submit(() -> {
                start.await();
                return create(REQUEST).andReturn().getResponse().getStatus();
            });
            var deleteStatus = executor.submit(() -> {
                start.await();
                return mvc.perform(delete(ARTISTS + "/1")).andReturn().getResponse().getStatus();
            });
            start.countDown();
            int creation = createStatus.get();
            int deletion = deleteStatus.get();
            assertTrue((creation == 201 && deletion == 409) || (creation == 404 && deletion == 204),
                    () -> "Alta de álbum: " + creation + ", borrado de artista: " + deletion);
        }
    }

    private ResultActions create(String body) throws Exception {
        return mvc.perform(post(ALBUMS).contentType(MediaType.APPLICATION_JSON).content(body));
    }
}
