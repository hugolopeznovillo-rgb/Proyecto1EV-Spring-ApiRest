package com.joyfe.music.exception;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class MusicExceptionTests {

    @ParameterizedTest
    @MethodSource("domainErrors")
    void springMapsDomainExceptionsToExpectedHttpStatus(
            MusicException exception, int expectedStatus, String expectedMessage) throws Exception {
        assertEquals(expectedMessage, exception.getMessage());
        var mvc = MockMvcBuilders.standaloneSetup(new FailingController(exception)).build();

        var result = mvc.perform(get("/failure"))
                .andExpect(status().is(expectedStatus))
                .andReturn();

        assertSame(exception, result.getResolvedException());
    }

    static Stream<Arguments> domainErrors() {
        return Stream.of(
                Arguments.of(new ArtistNotFoundException(12), 404,
                        "No existe un artista con id 12"),
                Arguments.of(new AlbumNotFoundException(34), 404,
                        "No existe un álbum con id 34"),
                Arguments.of(new ArtistAlreadyExistsException("Artista Trap"), 409,
                        "Ya existe un artista con el nombre Artista Trap"),
                Arguments.of(new AlbumAlreadyExistsException(12, "Primer álbum"), 409,
                        "El artista con id 12 ya tiene un álbum con el título Primer álbum"),
                Arguments.of(new ArtistHasAlbumsException(12), 409,
                        "No se puede eliminar el artista con id 12 porque tiene álbumes"),
                Arguments.of(new InvalidMusicDataException("El número de canciones debe ser positivo"), 400,
                        "El número de canciones debe ser positivo")
        );
    }

    // Controlador exclusivo del test: comprueba la resolución HTTP real de Spring.
    @RestController
    static class FailingController {
        private final MusicException exception;

        FailingController(MusicException exception) {
            this.exception = exception;
        }

        @GetMapping("/failure")
        public void fail() {
            throw exception;
        }
    }
}
