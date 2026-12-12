package com.joyfe.music.config;

import com.joyfe.music.service.AlbumService;
import com.joyfe.music.service.ArtistService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class DataLoader implements ApplicationRunner {

    private static final Logger LOG = LoggerFactory.getLogger(DataLoader.class);
    private final ArtistService artists;
    private final AlbumService albums;

    public DataLoader(ArtistService artists, AlbumService albums) {
        this.artists = artists;
        this.albums = albums;
    }

    @Override
    public void run(ApplicationArguments args) {
        SampleData.load(artists, albums);
        LOG.info("Catálogo musical de ejemplo cargado");
    }
}
