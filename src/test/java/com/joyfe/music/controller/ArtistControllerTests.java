package com.joyfe.music.controller;

import com.joyfe.music.mapper.ArtistMapper;
import com.joyfe.music.model.Album;
import com.joyfe.music.model.AlbumStatus;
import com.joyfe.music.model.AlbumType;
import com.joyfe.music.repository.memory.InMemoryAlbumRepository;
import com.joyfe.music.repository.memory.InMemoryArtistRepository;
import com.joyfe.music.service.ArtistService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ArtistControllerTests {

    private static final String ARTISTS = "/api/v1/artists";
    private static final String REQUEST = """
            {"name":" Artista Trap ","country":" España ","debutYear":2015,"genre":"TRAP","active":false}
            """;

    private InMemoryAlbumRepository albums;
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        albums = new InMemoryAlbumRepository();
        var clock = Clock.fixed(Instant.parse("2026-01-01T00:00:00Z"), ZoneOffset.UTC);
        var service = new ArtistService(new InMemoryArtistRepository(), albums, new ArtistMapper(), clock);
        mvc = MockMvcBuilders.standaloneSetup(new ArtistController(service)).build();
    }

    @Test
    void createsListsReplacesAndDeletesAnArtist() throws Exception {
        mvc.perform(get(ARTISTS)).andExpect(status().isOk()).andExpect(content().json("[]"));
        create(REQUEST).andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost" + ARTISTS + "/1"))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Artista Trap"))
                .andExpect(jsonPath("$.country").value("España"))
                .andExpect(jsonPath("$.active").value(false));
        mvc.perform(get(ARTISTS + "/1")).andExpect(status().isOk())
                .andExpect(jsonPath("$.debutYear").value(2015))
                .andExpect(jsonPath("$.genre").value("TRAP"));
        mvc.perform(get(ARTISTS)).andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(1));
        replace(1, REQUEST.replace("Artista Trap", "artista trap").replace("false", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("artista trap"))
                .andExpect(jsonPath("$.active").value(true));
        mvc.perform(delete(ARTISTS + "/1")).andExpect(status().isNoContent()).andExpect(content().string(""));
        mvc.perform(get(ARTISTS)).andExpect(status().isOk()).andExpect(content().json("[]"));
    }

    @Test
    void returnsNotFoundForAnUnknownArtist() throws Exception {
        mvc.perform(get(ARTISTS + "/1")).andExpect(status().isNotFound());
        replace(1, REQUEST).andExpect(status().isNotFound());
        mvc.perform(delete(ARTISTS + "/1")).andExpect(status().isNotFound());
    }

    @Test
    void rejectsDuplicateNamesOnCreateAndReplace() throws Exception {
        create(REQUEST).andExpect(status().isCreated());
        create(REQUEST.replace(" Artista Trap ", "artista trap")).andExpect(status().isConflict());
        create(REQUEST.replace("Artista Trap", "Otro artista")).andExpect(status().isCreated());
        replace(2, REQUEST.replace("Artista Trap", "ARTISTA TRAP")).andExpect(status().isConflict());
        mvc.perform(get(ARTISTS + "/2")).andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Otro artista"));
    }

    @Test
    void protectsArtistsWithAlbumsAndChecksTheDebutYearAgainstReleaseDates() throws Exception {
        create(REQUEST).andExpect(status().isCreated());
        albums.save(new Album(albums.nextId(), 1, "Disco", LocalDate.of(2017, 5, 1),
                7, AlbumType.STUDIO, AlbumStatus.RELEASED));

        mvc.perform(delete(ARTISTS + "/1")).andExpect(status().isConflict());
        replace(1, REQUEST.replace("2015", "2018")).andExpect(status().isBadRequest());
        mvc.perform(get(ARTISTS + "/1")).andExpect(status().isOk())
                .andExpect(jsonPath("$.debutYear").value(2015));
        replace(1, REQUEST.replace("2015", "2017")).andExpect(status().isOk())
                .andExpect(jsonPath("$.debutYear").value(2017));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "{\"name\":null,\"country\":\"España\",\"debutYear\":2015,\"genre\":\"TRAP\",\"active\":false}",
            "{\"name\":\"Artista\",\"country\":\"   \",\"debutYear\":2015,\"genre\":\"TRAP\",\"active\":false}",
            "{\"name\":\"Artista\",\"country\":\"España\",\"debutYear\":1899,\"genre\":\"TRAP\",\"active\":false}",
            "{\"name\":\"Artista\",\"country\":\"España\",\"debutYear\":2027,\"genre\":\"TRAP\",\"active\":false}",
            "{\"name\":\"Artista\",\"country\":\"España\",\"genre\":\"TRAP\",\"active\":false}",
            "{\"name\":\"Artista\",\"country\":\"España\",\"debutYear\":2015,\"active\":false}",
            "{\"name\":\"Artista\",\"country\":\"España\",\"debutYear\":2015,\"genre\":\"TRAP\"}"
    })
    void rejectsInvalidArtistData(String body) throws Exception {
        create(REQUEST).andExpect(status().isCreated());
        create(body).andExpect(status().isBadRequest());
        replace(1, body).andExpect(status().isBadRequest());
    }

    private ResultActions create(String body) throws Exception {
        return mvc.perform(post(ARTISTS).contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private ResultActions replace(long id, String body) throws Exception {
        return mvc.perform(put(ARTISTS + "/{id}", id).contentType(MediaType.APPLICATION_JSON).content(body));
    }
}
