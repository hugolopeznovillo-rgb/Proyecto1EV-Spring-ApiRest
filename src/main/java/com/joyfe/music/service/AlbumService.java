package com.joyfe.music.service;

import com.joyfe.music.dto.request.AlbumRequest;
import com.joyfe.music.dto.response.AlbumResponse;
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

    public List<AlbumResponse> findAll(AlbumType type, AlbumStatus status) {
        synchronized (artistRepository) {
            return albumRepository.findAll().stream()
                    .filter(album -> type == null || album.type() == type)
                    .filter(album -> status == null || album.status() == status)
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
            return save(null, request, request.status());
        }
    }

    public AlbumResponse replace(long id, AlbumRequest request) {
        synchronized (artistRepository) {
            Album album = getAlbum(id);
            return save(id, request, album.status());
        }
    }

    public AlbumResponse changeStatus(long id, AlbumStatus status) {
        synchronized (artistRepository) {
            Album album = getAlbum(id);
            Artist artist = getArtist(album.artistId());
            if (album.status() == status) {
                return albumMapper.toResponse(album, artist);
            }
            validateReleaseStatus(album.releaseDate(), status);
            validateTransition(album.status(), status);
            Album updated = new Album(album.id(), album.artistId(), album.title(),
                    album.releaseDate(), album.trackCount(), album.type(), status);
            return albumMapper.toResponse(albumRepository.save(updated), artist);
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

    private AlbumResponse save(Long id, AlbumRequest request, AlbumStatus status) {
        Long artistId = request.artistId();
        if (artistId == null) {
            throw new InvalidMusicDataException("El identificador del artista es obligatorio");
        }
        Artist artist = getArtist(artistId);
        AlbumRequest validated = validate(request, artist, status);
        if (albumRepository.findByArtistIdAndTitleIgnoreCase(artistId, validated.title())
                .filter(album -> id == null || album.id() != id)
                .isPresent()) {
            throw new AlbumAlreadyExistsException(artistId, validated.title());
        }
        long albumId = id == null ? albumRepository.nextId() : id;
        Album saved = albumRepository.save(albumMapper.toEntity(albumId, validated));
        return albumMapper.toResponse(saved, artist);
    }

    private AlbumRequest validate(AlbumRequest request, Artist artist, AlbumStatus status) {
        if (request.title() == null || request.title().isBlank()) {
            throw new InvalidMusicDataException("El título del álbum es obligatorio");
        }
        if (request.trackCount() == null || request.trackCount() <= 0) {
            throw new InvalidMusicDataException("El número de canciones debe ser positivo");
        }
        if (request.type() == null) {
            throw new InvalidMusicDataException("El tipo de álbum es obligatorio");
        }
        LocalDate releaseDate = request.releaseDate();
        if (releaseDate == null) {
            throw new InvalidMusicDataException("La fecha de lanzamiento es obligatoria");
        }
        if (releaseDate.getYear() < artist.debutYear()) {
            throw new InvalidMusicDataException("La fecha de lanzamiento no puede ser anterior al año de debut");
        }
        validateReleaseStatus(releaseDate, status);
        return new AlbumRequest(artist.id(), request.title().strip(), releaseDate,
                request.trackCount(), request.type(), status);
    }

    private void validateTransition(AlbumStatus current, AlbumStatus next) {
        boolean allowed = switch (current) {
            case DRAFT -> next == AlbumStatus.RELEASED;
            case RELEASED -> next == AlbumStatus.ARCHIVED;
            case ARCHIVED -> false;
        };
        if (!allowed) {
            throw new InvalidMusicDataException("El álbum no puede cambiar de " + current + " a " + next);
        }
    }

    private void validateReleaseStatus(LocalDate releaseDate, AlbumStatus status) {
        if (status == null) {
            throw new InvalidMusicDataException("El estado del álbum es obligatorio");
        }
        if (status == AlbumStatus.RELEASED && releaseDate.isAfter(LocalDate.now(clock))) {
            throw new InvalidMusicDataException("Un álbum publicado no puede tener una fecha de lanzamiento futura");
        }
    }
}
