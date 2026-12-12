package com.joyfe.music.service;

import com.joyfe.music.dto.AlbumRequest;
import com.joyfe.music.dto.AlbumResponse;
import com.joyfe.music.exception.AlbumAlreadyExistsException;
import com.joyfe.music.exception.AlbumNotFoundException;
import com.joyfe.music.exception.ArtistNotFoundException;
import com.joyfe.music.exception.InvalidMusicDataException;
import com.joyfe.music.mapper.AlbumMapper;
import com.joyfe.music.model.Album;
import com.joyfe.music.model.AlbumStatus;
import com.joyfe.music.model.AlbumType;
import com.joyfe.music.model.Artist;
import com.joyfe.music.repository.AlbumRepository;
import com.joyfe.music.repository.ArtistRepository;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

@Service
public class AlbumService {

    private final AlbumRepository albumRepository;
    private final ArtistRepository artistRepository;
    private final AlbumMapper albumMapper;
    private final Clock clock;

    public AlbumService(AlbumRepository albumRepository, ArtistRepository artistRepository,
                        AlbumMapper albumMapper, Clock clock) {
        this.albumRepository = albumRepository;
        this.artistRepository = artistRepository;
        this.albumMapper = albumMapper;
        this.clock = clock;
    }

    public List<AlbumResponse> findAll(AlbumType type) {
        synchronized (artistRepository) {
            return albumRepository.findAll().stream()
                    .filter(album -> type == null || album.type() == type)
                    .map(album -> albumMapper.toResponse(album, getArtist(album.artistId())))
                    .toList();
        }
    }

    public AlbumResponse findById(long id) {
        synchronized (artistRepository) {
            Album album = getAlbum(id);
            return albumMapper.toResponse(album, getArtist(album.artistId()));
        }
    }

    public List<AlbumResponse> findByArtistId(long artistId) {
        synchronized (artistRepository) {
            Artist artist = getArtist(artistId);
            return albumRepository.findByArtistId(artistId).stream()
                    .map(album -> albumMapper.toResponse(album, artist))
                    .toList();
        }
    }

    public AlbumResponse create(AlbumRequest request) {
        // El mismo monitor protege el borrado del artista y el alta de sus álbumes.
        synchronized (artistRepository) {
            Long artistId = request.artistId();
            if (artistId == null) {
                throw new InvalidMusicDataException("El identificador del artista es obligatorio");
            }
            Artist artist = getArtist(artistId);
            AlbumRequest validated = validate(request, artist);
            if (albumRepository.findByArtistIdAndTitleIgnoreCase(artistId, validated.title()).isPresent()) {
                throw new AlbumAlreadyExistsException(artistId, validated.title());
            }
            Album saved = albumRepository.save(albumMapper.toEntity(albumRepository.nextId(), validated));
            return albumMapper.toResponse(saved, artist);
        }
    }

    public void delete(long id) {
        synchronized (artistRepository) {
            if (!albumRepository.deleteById(id)) {
                throw new AlbumNotFoundException(id);
            }
        }
    }

    private Album getAlbum(long id) {
        return albumRepository.findById(id).orElseThrow(() -> new AlbumNotFoundException(id));
    }

    private Artist getArtist(long id) {
        return artistRepository.findById(id).orElseThrow(() -> new ArtistNotFoundException(id));
    }

    private AlbumRequest validate(AlbumRequest request, Artist artist) {
        if (request.title() == null || request.title().isBlank()) {
            throw new InvalidMusicDataException("El título del álbum es obligatorio");
        }
        if (request.trackCount() == null || request.trackCount() <= 0) {
            throw new InvalidMusicDataException("El número de canciones debe ser positivo");
        }
        if (request.type() == null) {
            throw new InvalidMusicDataException("El tipo de álbum es obligatorio");
        }
        if (request.status() == null) {
            throw new InvalidMusicDataException("El estado del álbum es obligatorio");
        }
        LocalDate releaseDate = request.releaseDate();
        if (releaseDate == null) {
            throw new InvalidMusicDataException("La fecha de lanzamiento es obligatoria");
        }
        if (releaseDate.getYear() < artist.debutYear()) {
            throw new InvalidMusicDataException("La fecha de lanzamiento no puede ser anterior al año de debut");
        }
        if (request.status() == AlbumStatus.RELEASED && releaseDate.isAfter(LocalDate.now(clock))) {
            throw new InvalidMusicDataException("Un álbum publicado no puede tener una fecha de lanzamiento futura");
        }
        return new AlbumRequest(artist.id(), request.title().strip(), releaseDate,
                request.trackCount(), request.type(), request.status());
    }
}
