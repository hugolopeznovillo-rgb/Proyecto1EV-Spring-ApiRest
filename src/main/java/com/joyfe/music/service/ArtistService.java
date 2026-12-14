package com.joyfe.music.service;

import com.joyfe.music.dto.request.ArtistRequest;
import com.joyfe.music.dto.response.ArtistResponse;
import com.joyfe.music.dto.response.ArtistStatsResponse;
import com.joyfe.music.exception.ArtistAlreadyExistsException;
import com.joyfe.music.exception.ArtistHasAlbumsException;
import com.joyfe.music.exception.ArtistNotFoundException;
import com.joyfe.music.exception.InvalidMusicDataException;
import com.joyfe.music.mapper.ArtistMapper;
import com.joyfe.music.model.Album;
import com.joyfe.music.model.AlbumStatus;
import com.joyfe.music.model.AlbumType;
import com.joyfe.music.model.Artist;
import com.joyfe.music.repository.AlbumRepository;
import com.joyfe.music.repository.ArtistRepository;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Year;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ArtistService {

    private final ArtistRepository artistRepository;
    private final AlbumRepository albumRepository;
    private final ArtistMapper artistMapper;
    private final Clock clock;

    public ArtistService(ArtistRepository artistRepository, AlbumRepository albumRepository,
                         ArtistMapper artistMapper, Clock clock) {
        this.artistRepository = artistRepository;
        this.albumRepository = albumRepository;
        this.artistMapper = artistMapper;
        this.clock = clock;
    }

    public List<ArtistResponse> findAll() {
        return artistRepository.findAll().stream()
                .map(artistMapper::toResponse)
                .toList();
    }

    public ArtistResponse findById(long id) {
        return artistMapper.toResponse(getArtist(id));
    }

    public ArtistStatsResponse stats(long id) {
        synchronized (artistRepository) {
            Artist artist = getArtist(id);
            List<Album> albums = albumRepository.findByArtistId(id);
            long totalTracks = albums.stream().mapToLong(Album::trackCount).sum();
            long releasedAlbums = albums.stream().filter(album -> album.status() == AlbumStatus.RELEASED).count();
            Map<AlbumType, Long> albumsByType = albums.stream()
                    .collect(Collectors.groupingBy(Album::type, Collectors.counting()));
            return new ArtistStatsResponse(id, artist.name(), albums.size(), totalTracks, releasedAlbums, albumsByType);
        }
    }

    public ArtistResponse create(ArtistRequest request) {
        ArtistRequest validated = validate(request);
        // La búsqueda de duplicados y el guardado deben ser una sola operación.
        synchronized (artistRepository) {
            rejectDuplicateName(validated.name(), null);
            return save(artistRepository.nextId(), validated);
        }
    }

    public ArtistResponse replace(long id, ArtistRequest request) {
        synchronized (artistRepository) {
            Artist artist = getArtist(id);
            ArtistRequest validated = validate(request);
            rejectDuplicateName(validated.name(), id);
            if (artist.debutYear() != validated.debutYear() && albumRepository.findByArtistId(id).stream()
                    .anyMatch(album -> album.releaseDate().getYear() < validated.debutYear())) {
                throw new InvalidMusicDataException(
                        "El año de debut no puede ser posterior al año de lanzamiento de sus álbumes");
            }
            return save(id, validated);
        }
    }

    public void delete(long id) {
        synchronized (artistRepository) {
            getArtist(id);
            if (!albumRepository.findByArtistId(id).isEmpty()) {
                throw new ArtistHasAlbumsException(id);
            }
            artistRepository.deleteById(id);
        }
    }

    private Artist getArtist(long id) {
        return artistRepository.findById(id).orElseThrow(() -> new ArtistNotFoundException(id));
    }

    private ArtistResponse save(long id, ArtistRequest request) {
        return artistMapper.toResponse(artistRepository.save(artistMapper.toEntity(id, request)));
    }

    private void rejectDuplicateName(String name, Long currentId) {
        if (artistRepository.findByNameIgnoreCase(name)
                .filter(artist -> currentId == null || artist.id() != currentId)
                .isPresent()) {
            throw new ArtistAlreadyExistsException(name);
        }
    }

    private ArtistRequest validate(ArtistRequest request) {
        String name = requiredText(request.name(), "El nombre del artista es obligatorio");
        String country = requiredText(request.country(), "El país del artista es obligatorio");
        Integer debutYear = request.debutYear();
        int currentYear = Year.now(clock).getValue();
        if (debutYear == null || debutYear < 1900 || debutYear > currentYear) {
            throw new InvalidMusicDataException("El año de debut debe estar entre 1900 y " + currentYear);
        }
        if (request.genre() == null) {
            throw new InvalidMusicDataException("El género del artista es obligatorio");
        }
        if (request.active() == null) {
            throw new InvalidMusicDataException("El estado de actividad del artista es obligatorio");
        }
        return new ArtistRequest(name, country, debutYear, request.genre(), request.active());
    }

    private String requiredText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new InvalidMusicDataException(message);
        }
        return value.strip();
    }
}
