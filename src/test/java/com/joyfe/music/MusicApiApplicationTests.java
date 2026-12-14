package com.joyfe.music;

import com.joyfe.music.dto.response.AlbumResponse;
import com.joyfe.music.dto.response.ArtistResponse;
import com.joyfe.music.model.AlbumStatus;
import com.joyfe.music.model.AlbumType;
import com.joyfe.music.model.MusicGenre;
import com.joyfe.music.service.AlbumService;
import com.joyfe.music.service.ArtistService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class MusicApiApplicationTests {

    @Test
    void loadsSampleCatalog(@Autowired ArtistService artists, @Autowired AlbumService albums) {
        var sampleArtists = artists.findAll();
        var sampleAlbums = albums.findAll(null, null);

        assertThat(sampleArtists).hasSize(5).allMatch(artist -> artist.genre() == MusicGenre.TRAP
                || artist.genre() == MusicGenre.REGGAETON);
        assertThat(sampleAlbums).hasSize(8);
        assertThat(sampleAlbums).extracting(AlbumResponse::type).contains(AlbumType.values());
        assertThat(sampleAlbums).extracting(AlbumResponse::status).contains(AlbumStatus.values());
        assertThat(sampleArtists).extracting(ArtistResponse::id)
                .anyMatch(id -> albums.findByArtistId(id).isEmpty());
    }

}
