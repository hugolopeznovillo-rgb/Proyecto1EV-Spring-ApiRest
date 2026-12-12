package com.joyfe.music.config;

import com.joyfe.music.dto.AlbumRequest;
import com.joyfe.music.dto.ArtistRequest;
import com.joyfe.music.model.AlbumStatus;
import com.joyfe.music.model.AlbumType;
import com.joyfe.music.model.MusicGenre;
import com.joyfe.music.service.AlbumService;
import com.joyfe.music.service.ArtistService;

import java.time.LocalDate;

final class SampleData {

    private SampleData() {
    }

    static void load(ArtistService artists, AlbumService albums) {
        long bruma = artists.create(new ArtistRequest("Bruma 808", "España", 2016, MusicGenre.TRAP, true)).id();
        long lia = artists.create(new ArtistRequest("Lía Volt", "México", 2017, MusicGenre.TRAP, true)).id();
        long sombra = artists.create(new ArtistRequest("Sombra Sur", "Argentina", 2018, MusicGenre.TRAP, true)).id();
        long nexo = artists.create(new ArtistRequest("Nexo Gris", "Chile", 2019, MusicGenre.TRAP, false)).id();
        artists.create(new ArtistRequest("Vértice Lunar", "Puerto Rico", 2021, MusicGenre.TRAP, true));

        albums.create(new AlbumRequest(bruma, "Horizonte de Humo", LocalDate.of(2020, 3, 6),
                10, AlbumType.STUDIO, AlbumStatus.RELEASED));
        albums.create(new AlbumRequest(bruma, "Pasos de Neón", LocalDate.of(2022, 6, 10),
                5, AlbumType.EP, AlbumStatus.RELEASED));
        albums.create(new AlbumRequest(bruma, "Después del Ruido", LocalDate.of(2024, 10, 4),
                8, AlbumType.STUDIO, AlbumStatus.DRAFT));
        albums.create(new AlbumRequest(lia, "Bajo Voltaje", LocalDate.of(2021, 2, 12),
                9, AlbumType.STUDIO, AlbumStatus.RELEASED));
        albums.create(new AlbumRequest(lia, "Noche en Directo", LocalDate.of(2023, 8, 18),
                7, AlbumType.LIVE, AlbumStatus.ARCHIVED));
        albums.create(new AlbumRequest(sombra, "Ciudad Sin Sol", LocalDate.of(2020, 11, 20),
                6, AlbumType.EP, AlbumStatus.RELEASED));
        albums.create(new AlbumRequest(sombra, "Frecuencia Sur", LocalDate.of(2024, 7, 5),
                12, AlbumType.COMPILATION, AlbumStatus.ARCHIVED));
        albums.create(new AlbumRequest(nexo, "Luces de Salida", LocalDate.of(2023, 5, 19),
                8, AlbumType.LIVE, AlbumStatus.RELEASED));
    }
}
