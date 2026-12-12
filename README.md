# Music API — artistas y álbumes de trap

Punto de partida del proyecto DWES a partir de la API de biblioteca proporcionada.
El proyecto utiliza el paquete `com.joyfe.music` y el nombre `music-api`.
El catálogo estará centrado en artistas y álbumes de trap; `MusicGenre` incluye `TRAP`.
Los recursos de biblioteca se mantienen temporalmente hasta su retirada en el paso 10.
El avance y los siguientes commits están descritos en [PLAN_DESARROLLO.md](PLAN_DESARROLLO.md).

El catálogo utiliza los modelos `Artist` y `Album` y los enumerados `MusicGenre`,
`AlbumType` y `AlbumStatus`.

Los repositorios de artistas y álbumes ya almacenan datos en memoria con
`ConcurrentHashMap` y generan IDs mediante `AtomicLong`. Incluyen búsquedas por
nombre de artista, álbumes de un artista y título dentro de un artista.

Las excepciones musicales heredan de `MusicException` y utilizan `@ResponseStatus`
para representar datos inválidos (`400`), recursos inexistentes (`404`) y conflictos
(`409`).

Artistas y álbumes ya tienen DTO de petición y respuesta y su propio mapper.
El servidor asigna el ID de cada recurso, y `AlbumResponse` incluye el nombre
del artista junto a su identificador.

## Endpoints de artistas

| Método | Ruta | Respuestas |
| --- | --- | --- |
| GET | `/api/v1/artists` | `200`, lista de artistas |
| GET | `/api/v1/artists/{id}` | `200`, `404` |
| POST | `/api/v1/artists` | `201` con `Location`, `400`, `409` |
| PUT | `/api/v1/artists/{id}` | `200`, `400`, `404`, `409` |
| DELETE | `/api/v1/artists/{id}` | `204`, `404`, `409` |
| GET | `/api/v1/artists/{id}/stats` | `200`, estadísticas, `404` |

## Endpoints de álbumes

| Método | Ruta | Respuestas |
| --- | --- | --- |
| GET | `/api/v1/albums` | `200`, filtros opcionales `type` y `status`, `400` si un filtro no es válido |
| GET | `/api/v1/albums/{id}` | `200`, `404` |
| GET | `/api/v1/artists/{id}/albums` | `200`, `404` si el artista no existe |
| POST | `/api/v1/albums` | `201` con `Location`, `400`, `404`, `409` |
| PUT | `/api/v1/albums/{id}` | `200`, `400`, `404`, `409` |
| PATCH | `/api/v1/albums/{id}/status` | `200`, `400`, `404` |
| DELETE | `/api/v1/albums/{id}` | `204`, `404` |

Los filtros `type` y `status` funcionan por separado. Una consulta como
`/api/v1/albums?type=STUDIO&status=RELEASED` devuelve los álbumes que cumplen ambos.

El PUT conserva el estado actual aunque el cuerpo incluya otro estado válido.
Para cambiarlo se usa PATCH con un cuerpo como `{"status":"RELEASED"}`.
Las transiciones permitidas son `DRAFT → RELEASED → ARCHIVED` y se puede
repetir el estado actual. La fecha de lanzamiento de un álbum publicado debe
ser igual o anterior a la fecha actual.

Las estadísticas incluyen el total de álbumes, canciones, álbumes con estado
`RELEASED` y recuentos por tipo. Un artista sin álbumes tiene totales a cero y
`albumsByType` vacío.

## Requisitos y arranque

- JDK 25 o superior (el proyecto compila para Java 25).
- Maven Wrapper incluido; no es necesario instalar Maven.
- Acceso a Internet en la primera ejecución para descargar Maven y las dependencias.

Desde PowerShell, en la raíz del proyecto:

```powershell
.\mvnw.cmd test
.\mvnw.cmd spring-boot:run
```

En Linux o macOS: `./mvnw test` y `./mvnw spring-boot:run`.

La aplicación utiliza Spring Boot 4.1.2 y arranca con el perfil `dev` en
`http://localhost:8080`. Para detenerla, pulsa `Ctrl+C`.

Comprobación de arranque desde otra terminal:

```powershell
Invoke-RestMethod http://localhost:8080/api/v1/artists
```

## Estructura existente

```text
src/main/java/com/joyfe/music/
├── config/       # Configuración y propiedades
├── controller/   # Endpoints HTTP
├── dto/          # Peticiones y respuestas
├── exception/    # Excepciones de dominio
├── mapper/       # Conversión entre modelos y DTO
├── model/        # Modelo de biblioteca y enumerados
├── repository/   # Interfaces e implementaciones en memoria
└── service/      # Lógica de negocio
src/main/resources/  # Configuración general y perfiles dev/test
src/test/java/       # Prueba de carga del contexto Spring
requests/            # Peticiones de ejemplo de la base
.mvn/wrapper/        # Configuración del Maven Wrapper
```

Los datos se almacenan en memoria. Hasta el paso 10, el catálogo musical arranca
vacío y se puede poblar creando artistas y álbumes con sus endpoints.
`target/`, los logs y los archivos `salida-*.txt` quedan fuera de Git.

El README definitivo y la colección Bruno corresponden a pasos posteriores del
plan de desarrollo.
