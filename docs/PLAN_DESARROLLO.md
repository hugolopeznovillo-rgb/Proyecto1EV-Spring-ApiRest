# Plan de desarrollo: API REST de artistas y álbumes de trap

## Objetivo y punto de partida

Construiremos un catálogo de música trap con Spring Boot. El recurso principal será
`Artist` (artista) y el secundario será `Album` (álbum). Un artista podrá tener
varios álbumes y cada álbum pertenecerá a un único artista.

El tema elegido es el trap. Los datos iniciales del paso 10 estarán centrados en
artistas y álbumes de este género. Se añade `TRAP` a `MusicGenre`, conservando los
otros valores para permitir clasificar artistas que también trabajen otros estilos.

Este documento adapta el plan proporcionado en `Plan-DesarrolloGabi.pdf` al tema
elegido. Las decisiones de campos y reglas que aparecen aquí son nuestra propuesta
de implementación. El enunciado oficial y las rúbricas del proyecto y la defensa
se han revisado. La plantilla del README figura en el apartado 10 del enunciado.

El primer commit ya está realizado y subido a `main`:

`cd64d85` — `chore: initialize base project from solution 06.06`

La API de biblioteca sirvió como base. Cada paso recoge los cambios y las
comprobaciones efectuadas durante su transformación en el catálogo de trap.

## Tecnología y organización

- Java 21 (LTS), Spring Boot 4.1.2 y Maven Wrapper. La base usaba Java 25; se bajó a
  la LTS 21 para que el proyecto arranque con los JDK habituales.
- Paquete final: `com.joyfe.music`.
- `artifactId`, `name` y `spring.application.name`: `music-api`.
- Prefijo de los endpoints: `/api/v1`.
- Almacenamiento en memoria mediante `ConcurrentHashMap` y generación de IDs con
  `AtomicLong`. Los datos se reinician al arrancar.
- Inyección de dependencias por constructor.
- Modelos y DTO mediante records; enumerados para los valores cerrados.
- Validaciones manuales en los servicios y excepciones con `@ResponseStatus`.
- Sin Lombok, base de datos, `@Valid` ni `@RestControllerAdvice`, siguiendo el plan.

Flujo habitual: `Controller → Service → Repository`; el servicio utiliza el mapper
para transformar modelos y DTO. Los controladores no acceden a repositorios.

```text
src/main/java/com/joyfe/music/
├── config/       # SampleData y DataLoader
├── controller/   # ArtistController y AlbumController
├── dto/          # Requests, responses, cambio de estado y estadísticas
├── exception/    # MusicException y excepciones HTTP específicas
├── mapper/       # ArtistMapper y AlbumMapper
├── model/        # Artist, Album y enumerados
├── repository/   # Interfaces e implementaciones en memoria
├── service/      # ArtistService y AlbumService
└── MusicApiApplication.java
src/main/resources/  # application.yml y perfiles
src/test/java/       # Pruebas necesarias
bruno/               # Colección de comprobaciones HTTP
```

## Recursos y campos

### Artista: `Artist`

| Campo | Tipo | Significado |
| --- | --- | --- |
| `id` | `long` | Identificador generado por el servidor |
| `name` | `String` | Nombre artístico único |
| `country` | `String` | País de origen |
| `debutYear` | `int` | Año de debut |
| `genre` | `MusicGenre` | Género principal |
| `active` | `boolean` | Indica si sigue en activo |

### Álbum: `Album`

| Campo | Tipo | Significado |
| --- | --- | --- |
| `id` | `long` | Identificador generado por el servidor |
| `artistId` | `long` | Artista al que pertenece |
| `title` | `String` | Título del álbum |
| `releaseDate` | `LocalDate` | Fecha de lanzamiento |
| `trackCount` | `int` | Número de canciones |
| `type` | `AlbumType` | Tipo de álbum, utilizado para filtrar |
| `status` | `AlbumStatus` | Estado de publicación, utilizado en PATCH y filtros |

Enumerados iniciales:

- `MusicGenre`: `POP`, `ROCK`, `HIP_HOP`, `TRAP`, `JAZZ`, `ELECTRONIC`, `OTHER`.
- `AlbumType`: `STUDIO`, `LIVE`, `EP`, `COMPILATION`.
- `AlbumStatus`: `DRAFT`, `RELEASED`, `ARCHIVED`.

`ArtistRequest` y `AlbumRequest` no incluirán `id`. Las respuestas incluirán el ID
generado. `AlbumResponse` incluirá además `artistName`, obtenido del artista.
El PATCH recibirá únicamente `AlbumStatusChange(status)`.

## Reglas de negocio

1. Los textos obligatorios no podrán ser nulos ni estar en blanco. Se eliminarán
   espacios en los extremos antes de almacenar y comparar.
2. No podrá repetirse el nombre de un artista, ignorando mayúsculas y minúsculas:
   se responderá `409 Conflict`.
3. El año de debut deberá estar entre 1900 y el año actual. Los campos obligatorios
   nulos y los valores fuera de rango producirán `400 Bad Request`.
4. No se podrá borrar un artista que tenga álbumes: `400 Bad Request`.
5. Crear o actualizar un álbum exigirá que exista su artista: `404 Not Found`.
6. El número de canciones deberá ser positivo y la fecha de lanzamiento no podrá
   ser anterior al año de debut del artista: `400 Bad Request`.
7. El título de un álbum será único dentro de un mismo artista, ignorando
   mayúsculas y minúsculas: `400 Bad Request`. Podrá repetirse en artistas diferentes.
8. En un PUT se excluirá el propio recurso al comprobar duplicados. Si se cambia
   el debut de un artista, se comprobará que siga siendo compatible con sus álbumes.
9. Transiciones de estado permitidas: `DRAFT → RELEASED → ARCHIVED`.
   Repetir el estado actual será válido; cualquier otra transición devolverá `400`.
   Un álbum `RELEASED` no podrá tener una fecha de lanzamiento futura.
10. El PUT de álbum podrá actualizar sus datos y artista, pero deberá conservar su
    estado actual; los cambios de estado se harán mediante PATCH. En POST también
    se validará la coherencia entre el estado inicial y la fecha de lanzamiento.
11. Solicitar, actualizar o borrar un recurso inexistente devolverá `404`.
    Un listado sin resultados devolverá `200` con `[]`.

Los filtros combinados se aplicarán con AND. Los enumerados desconocidos y el JSON
incorrecto deberán producir `400` mediante la conversión HTTP de Spring.

## Endpoints previstos

Todas las rutas de la tabla parten de `/api/v1`.

| Método | Ruta | Resultado correcto | Errores previstos |
| --- | --- | --- | --- |
| GET | `/artists` | `200`, lista de artistas | — |
| GET | `/artists/{id}` | `200`, artista | `404` |
| POST | `/artists` | `201` y cabecera `Location` | `400`, `409` |
| PUT | `/artists/{id}` | `200`, artista actualizado | `400`, `404`, `409` |
| DELETE | `/artists/{id}` | `204`, sin cuerpo | `400`, `404` |
| GET | `/artists/{id}/albums` | `200`, álbumes del artista | `404` |
| GET | `/albums?type=STUDIO&status=RELEASED` | `200`, ambos filtros opcionales | `400` |
| GET | `/albums/{id}` | `200`, álbum con nombre del artista | `404` |
| POST | `/albums` | `201` y cabecera `Location` | `400`, `404` |
| DELETE | `/albums/{id}` | `204`, sin cuerpo | `404` |
| PATCH | `/albums/{id}/status` | `200`, álbum actualizado | `400`, `404` |
| GET | `/artists/{id}/stats` | `200`, estadísticas | `404` |
| PUT | `/albums/{id}` | `200`, álbum actualizado | `400`, `404` |

Las estadísticas se calcularán con Streams: `artistId`, `artistName`, `totalAlbums`,
`totalTracks`, `releasedAlbums` y `albumsByType`. Para un artista sin álbumes se
devolverán contadores a cero.

## Desarrollo dividido por commits

Los doce pasos funcionales siguen el orden del PDF. Este documento puede guardarse
en un commit adicional `docs: plan artist and album API development`.
Cada commit reflejará trabajo real; no se crearán commits vacíos ni se alterarán fechas.

### 1. Base del proyecto — COMPLETADO

`chore: initialize base project from solution 06.06`

- Conservar la API de biblioteca proporcionada e inicializar Git.
- Verificar compilación, carga del contexto y arranque HTTP.
- Incluir Maven Wrapper, exclusiones de Git y guía básica de arranque.
- Evidencia: commit `cd64d85`, una prueba sin fallos y `GET /api/v1/library → 200`.

### 2. Adaptación del paquete y configuración — COMPLETADO

`refactor: rename base package and configure project metadata`

- Mover `com.joyfe.library` a `com.joyfe.music`, incluidos imports y tests.
- Renombrar la clase principal a `MusicApiApplication`.
- Actualizar los metadatos de Maven y el nombre de aplicación a `music-api`.
- Revisar propiedades, niveles de logging y perfiles tras el cambio de paquete.
- Mantener temporalmente los recursos de biblioteca hasta el paso 10.
- Comprobar: `mvnw.cmd test` y arranque de la aplicación.
- Limpieza: eliminados los archivos locales `salida-*.txt` y los metadatos vacíos
  de Maven. Se conserva el código de biblioteca hasta el paso 10.

### 3. Modelo musical — COMPLETADO

`feat(model): create artist and album records and enums`

- Crear `Artist`, `Album`, `MusicGenre`, `AlbumType` y `AlbumStatus`.
- Usar los campos definidos en este documento y la relación mediante `artistId`.
- Mantener las reglas de negocio en los servicios que se añadirán después.
- Comprobar: compilación y tipos de los modelos.

### 4. Repositorios en memoria — COMPLETADO

`feat(repository): implement in-memory artist and album repositories`

- Crear las interfaces y las implementaciones `InMemoryArtistRepository` e
  `InMemoryAlbumRepository`.
- Usar `ConcurrentHashMap<Long, ...>`, `AtomicLong` y `nextId()` por recurso.
- Añadir operaciones de listado, búsqueda, guardado y borrado.
- Añadir consultas propias por nombre, por artista y por título dentro del artista.
- Comprobar: IDs generados, consulta y sustitución de registros sin duplicar IDs.
- Implementados `ArtistRepository`, `AlbumRepository` y sus versiones en memoria,
  reutilizando la interfaz genérica de la base. Los listados se ordenan por ID.
- Las búsquedas de nombre y título ignoran mayúsculas y espacios en los extremos.
  El servicio deberá validar los datos antes de llamar al repositorio y usar
  `nextId()` en cada creación; `save()` conserva el ID recibido para permitir PUT.
- Pruebas: ciclo de guardado, actualización y borrado; consultas por artista;
  y creación concurrente de 500 artistas y álbumes con ocho hilos.
- `ConcurrentHashMap` y `AtomicLong` protegen las operaciones individuales y la
  generación de IDs. No hacen atómica una futura comprobación de duplicados seguida
  de un guardado; esa coordinación deberá resolverse al implementar los servicios.

### 5. Excepciones del dominio — COMPLETADO

`feat(exception): add music domain and HTTP status exceptions`

- Crear `MusicException` como base de las excepciones del nuevo dominio.
- Añadir excepciones para artista y álbum inexistentes (`404`), nombre de artista
  duplicado (`409`), título de álbum duplicado (`400`), artista con álbumes (`400`)
  y reglas de negocio inválidas (`400`).
- Utilizar mensajes claros y `@ResponseStatus` en las excepciones correspondientes.
- Comprobar: compilación y correspondencia entre excepciones y códigos HTTP.
- Base abstracta `MusicException`; `ArtistNotFoundException` y
  `AlbumNotFoundException` para `404`; `ArtistAlreadyExistsException` para `409`;
  `AlbumAlreadyExistsException` para `400`;
  `ArtistHasAlbumsException` para `400`;
  `InvalidMusicDataException` para reglas inválidas (`400`).
- Pruebas con MockMvc para verificar los seis casos mediante el mecanismo HTTP de
  Spring. Los endpoints y sus validaciones se implementarán en los pasos 7–9.
- Se incorpora el tema trap y el valor `MusicGenre.TRAP` por elección del usuario.

### 6. DTO y mappers — COMPLETADO

`feat(dto): add artist and album request response records and mappers`

- Crear requests sin ID y responses con ID.
- Crear `ArtistMapper` y `AlbumMapper` como componentes Spring.
- Incluir `artistName` en `AlbumResponse` sin exponer los modelos directamente.
- Pasar el artista al mapper desde el servicio, sin acceder a repositorios en el mapper.
- Comprobar: correspondencia de campos y respuesta enriquecida de álbum.
- Los requests usan tipos envoltorio en los campos numéricos y booleanos
  obligatorios para que el servicio distinga un campo ausente de un cero o
  un `false` explícito. Los mappers reciben el ID del servicio y, para construir
  `AlbumResponse`, el artista que el servicio ya ha consultado.
- Verificado con Java 25: las 10 pruebas existentes pasan. Una comprobación
  directa con Jackson confirma la conversión de campos y el JSON de las respuestas.

### 7. CRUD de artistas — COMPLETADO

`feat(artist): implement artist service and CRUD endpoints`

- Crear `ArtistService` y `ArtistController` con los cinco endpoints principales.
- Validar nombre único, textos, año de debut y compatibilidad con álbumes existentes.
- Impedir borrar artistas con álbumes.
- Crear con `201 + Location` y borrar con `204` sin cuerpo.
- Comprobar: casos correctos y errores `400`, `404` y `409`, incluyendo PUT del
  mismo artista y PUT con el nombre de otro artista.
- El servicio usa el reloj del perfil para validar el año de debut y coordina las
  escrituras con el monitor del repositorio de artistas. Las escrituras de álbumes
  del paso 8 deben usar el mismo monitor al comprobar su relación con el artista.
- Verificado con Java 25: 21 pruebas sin fallos y recorrido de los cinco endpoints
  por HTTP con la aplicación arrancada.

### 8. Álbumes y filtro por tipo — COMPLETADO

`feat(album): implement album endpoints and optional type filter`

- Crear `AlbumService` y `AlbumController`.
- Añadir listado general, consulta individual, creación, borrado y listado por artista.
- Añadir filtro opcional `type` en el servicio.
- Validar artista existente, título único por artista, canciones, fechas y estado inicial.
- Comprobar: `201 + Location`, `204`, errores del dominio y artista sin álbumes.
- Se usa el monitor compartido con artistas para mantener la relación durante las
  consultas y escrituras. Verificado con Java 25: 35 pruebas sin fallos, incluida
  la creación de un álbum simultánea al borrado de su artista.

### 9. Ampliaciones — COMPLETADO

`feat(extensions): add album status patch artist stats and combined filters`

- Añadir PATCH de estado y validar las transiciones previstas.
- Añadir estadísticas por artista calculadas con Streams.
- Añadir PUT de álbum con validaciones y conservación del estado actual.
- Añadir filtro opcional `status`, combinable con `type`.
- Comprobar: filtros solos y combinados, cambios de estado válidos e inválidos,
  estadísticas sin álbumes y PUT con artista inexistente o título duplicado.
- Los filtros se combinan con AND. El PUT conserva el estado actual aunque el
  cuerpo incluya otro estado válido. Para un artista sin álbumes, los contadores
  son cero y `albumsByType` es un objeto vacío.
- Verificado con Java 25: 41 pruebas sin fallos y recorrido por HTTP de los
  endpoints de álbumes y estadísticas con la aplicación arrancada.

### 10. Datos de ejemplo y retirada de la biblioteca — COMPLETADO

`feat(data): seed music catalog and remove legacy library code`

- Crear `config/SampleData` y `config/DataLoader` para el catálogo musical.
- Cargar al menos cinco artistas y ocho álbumes; dejar un artista sin álbumes.
- Incluir diferentes tipos y estados para poder demostrar filtros y PATCH.
- Elegir artistas y álbumes de trap e incluir `MusicGenre.TRAP` en los datos.
- Eliminar modelos, servicios, controladores, DTO, mappers, excepciones, configuración
  y peticiones exclusivos de la biblioteca; revisar los perfiles y el reloj usado.
- Comprobar: arranque limpio, datos coherentes y ausencia de endpoints de biblioteca.
- Los datos son ficticios y se cargan mediante los servicios para aplicar las
  mismas validaciones que en HTTP. Myke Towers comienza sin álbumes.
- `clean verify` con Java 25 completado. Las 41 pruebas pasan, incluida la carga
  de cinco artistas y ocho álbumes con el perfil `test`.

### 11. Colección Bruno y comprobaciones — COMPLETADO

`test(bruno): add artist and album success and error requests`

- Crear `bruno/` con peticiones numeradas y código esperado en sus nombres.
- Cubrir los trece endpoints, cabeceras `Location`, filtros y respuestas `400/404/409`.
- Añadir un recorrido ordenado: crear artista, crear álbum, impedir borrar artista,
  borrar álbum y finalmente borrar artista.
- Usar variables de colección para la URL base y los IDs creados, evitando depender
  de IDs fijos en las peticiones de creación y borrado.
- Añadir pruebas automatizadas de las reglas y transiciones que lo necesiten.
- Comprobar: ejecutar la colección desde un arranque con datos conocidos y revisar
  que las peticiones previas no invaliden los resultados de las siguientes.
- La colección separa las consultas del recorrido CRUD. Bruno CLI 4.4.0
  ejecutó dos veces seguidas las 43 peticiones y sus 77 aserciones. Después
  quedaron los cinco artistas y ocho álbumes iniciales.

### 12. Documentación y revisión de entrega — COMPLETADO

`docs: document music API and verify final delivery`

- Completar el README con tema, requisitos, arranque, estructura, endpoints, ejemplos,
  reglas, ampliaciones y decisiones. El README sigue la plantilla del enunciado.
- Revisar este plan y marcar los pasos efectivamente terminados.
- Ejecutar `mvnw.cmd clean verify`, arrancar la API y comprobar la colección Bruno.
- Ejecutar `mvnw.cmd clean` después de las comprobaciones para preparar el ZIP.
- Verificar que la entrega contiene código, wrapper, documentación, Bruno e historial
  `.git/`, excluyendo cachés, logs, `target/` y archivos del IDE.
- Probar el proyecto descomprimido en otra carpeta antes de entregar.
- La entrega se prepara con el nombre `P1_LopezNovilloHugo.zip`. La colección
  cubre los 13 endpoints y tiene un entorno Local para ejecutar la demostración.

## Forma de trabajar en cada paso

1. Revisar el estado de Git y el alcance del siguiente commit.
2. Implementar ese paso manteniendo las capas y convenciones acordadas.
3. Compilar, ejecutar las comprobaciones correspondientes y revisar el diff.
4. Crear el commit con su mensaje y actualizar el avance de este documento.
