package com.joyfe.music.data;

import com.joyfe.music.dto.request.AlbumRequest;
import com.joyfe.music.dto.request.ArtistRequest;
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
        // Artistas y discos reales de trap y reggaeton. Fechas y número de canciones de la edición estándar.
        long badBunny = artists.create(new ArtistRequest("Bad Bunny", "Puerto Rico", 2016, MusicGenre.REGGAETON, true)).id();
        long daddyYankee = artists.create(new ArtistRequest("Daddy Yankee", "Puerto Rico", 1995, MusicGenre.REGGAETON, false)).id();
        long duki = artists.create(new ArtistRequest("Duki", "Argentina", 2016, MusicGenre.TRAP, true)).id();
        long badGyal = artists.create(new ArtistRequest("Bad Gyal", "España", 2016, MusicGenre.REGGAETON, true)).id();
        // Myke Towers empieza sin álbumes para poder probar el borrado y las estadísticas vacías.
        artists.create(new ArtistRequest("Myke Towers", "Puerto Rico", 2016, MusicGenre.TRAP, true));

        albums.create(new AlbumRequest(badBunny, "X 100PRE", LocalDate.of(2018, 12, 24),
                15, AlbumType.STUDIO, AlbumStatus.RELEASED));
        albums.create(new AlbumRequest(badBunny, "Las Que No Iban a Salir", LocalDate.of(2020, 5, 10),
                10, AlbumType.COMPILATION, AlbumStatus.RELEASED));
        albums.create(new AlbumRequest(badBunny, "Debí Tirar Más Fotos", LocalDate.of(2025, 1, 5),
                17, AlbumType.STUDIO, AlbumStatus.DRAFT));
        albums.create(new AlbumRequest(daddyYankee, "Barrio Fino", LocalDate.of(2004, 7, 13),
                21, AlbumType.STUDIO, AlbumStatus.RELEASED));
        albums.create(new AlbumRequest(daddyYankee, "Barrio Fino en Directo", LocalDate.of(2005, 12, 13),
                16, AlbumType.LIVE, AlbumStatus.ARCHIVED));
        albums.create(new AlbumRequest(duki, "Temporada de Reggaetón", LocalDate.of(2021, 11, 25),
                7, AlbumType.EP, AlbumStatus.RELEASED));
        albums.create(new AlbumRequest(duki, "Temporada de Reggaetón 2", LocalDate.of(2022, 6, 23),
                8, AlbumType.EP, AlbumStatus.ARCHIVED));
        albums.create(new AlbumRequest(badGyal, "Warm Up", LocalDate.of(2021, 3, 19),
                8, AlbumType.EP, AlbumStatus.RELEASED));
    }
}
