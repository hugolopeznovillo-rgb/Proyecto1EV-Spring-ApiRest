# Music API — catálogo de trap y reggaeton

Autor: Hugo López Novillo · 2.º DAW · DWES · Proyecto 1

## Tema

La API gestiona un catálogo de artistas de trap y reggaeton y sus álbumes. Un artista puede tener varios álbumes y cada álbum pertenece a un artista mediante `artistId`. Los datos viven en memoria y al reiniciar se recupera el catálogo inicial de cinco artistas y ocho álbumes reales.

## Cómo arrancarla

Hace falta un **JDK 21 o superior** y conexión a Internet la primera vez que se ejecuta Maven Wrapper. Desde la raíz del proyecto, en PowerShell o CMD:

```powershell
.\arrancar.cmd
```

El script busca un JDK 21+ instalado (usa `JAVA_HOME` si ya apunta a uno válido) y lanza `mvnw.cmd spring-boot:run`, así que funciona aunque el `java` del PATH sea una versión antigua.

Si prefieres lanzarlo a mano, apunta antes `JAVA_HOME` a tu JDK:

```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21.0.12"
.\mvnw.cmd spring-boot:run
```

En Linux o macOS, usa `./mvnw spring-boot:run`. Para comprobar que ha arrancado, abre [la API local](http://localhost:8080/api/v1). El navegador te llevará al listado de artistas. Para detenerla, pulsa `Ctrl+C`.

## Pruebas con Bruno

1. Arranca la API. En Bruno, elige **Open Collection** y selecciona la carpeta [`bruno/`](bruno/).
2. Abre **01 GET Listar artistas 200** y pulsa **Send**. La colección define `baseUrl` como `http://localhost:8080/api/v1` y funciona también sin seleccionar el entorno **Local**.
3. En el menú de la colección, elige **Run Collection**. La colección incluye **43 peticiones** numeradas y cada nombre indica el código HTTP esperado.

| Carpeta | Qué puedes probar |
| --- | --- |
| **01 Consultas del catálogo** | Listados, detalle, filtros, estadísticas y consultas a IDs inexistentes. Puedes lanzar sus peticiones sueltas. |
| **02 Recorrido CRUD** | Crea y modifica un artista y su álbum, comprueba los conflictos, publica y archiva el álbum y borra los dos registros temporales. Empieza por **19 POST Crear artista 201**. |

Los códigos `400`, `404` y `409` que aparecen en los nombres son resultados esperados. Los dos POST del recorrido guardan automáticamente los ID devueltos en `demoArtistId` y `demoAlbumId`. Si interrumpes el recorrido, reinicia la API para recuperar los datos de inicio antes de repetirlo.

Desde terminal, con Bruno CLI disponible y la API arrancada:

```powershell
cd bruno
bru run --bail
```

### Datos de ejemplo

| ID | Artista | País | Álbumes |
| --- | --- | --- | ---: |
| 1 | Bad Bunny | Puerto Rico | 3: X 100PRE, Las Que No Iban a Salir, Debí Tirar Más Fotos |
| 2 | Daddy Yankee | Puerto Rico | 2: Barrio Fino, Barrio Fino en Directo |
| 3 | Duki | Argentina | 2: Temporada de Reggaetón, Temporada de Reggaetón 2 |
| 4 | Bad Gyal | España | 1: Warm Up |
| 5 | Myke Towers | Puerto Rico | 0 |

El recorrido CRUD de Bruno da de alta a Quevedo (España) con su nombre real, lo renombra y le crea su primer disco, *Donde Quiero Estar*. Al final borra los dos registros.

## Endpoints

Todas las rutas de la tabla parten de `/api/v1`.

| Método | Ruta | Qué hace | Respuestas |
| --- | --- | --- | --- |
| GET | `/artists` | Lista artistas. | `200` |
| GET | `/artists/{id}` | Consulta un artista. | `200`, `404` |
| POST | `/artists` | Crea un artista. | `201` con `Location`, `400`, `409` |
| PUT | `/artists/{id}` | Sustituye los datos de un artista. | `200`, `400`, `404`, `409` |
| DELETE | `/artists/{id}` | Borra un artista sin álbumes. | `204`, `404`, `409` |
| GET | `/artists/{id}/albums` | Lista los álbumes del artista. | `200`, `404` |
| GET | `/albums` | Lista álbumes con filtros opcionales `type` y `status`. | `200`, `400` |
| GET | `/albums/{id}` | Consulta un álbum e incluye `artistName`. | `200`, `404` |
| POST | `/albums` | Crea un álbum para un artista existente. | `201` con `Location`, `400`, `404`, `409` |
| DELETE | `/albums/{id}` | Borra un álbum. | `204`, `404` |
| PATCH | `/albums/{id}/status` | Cambia únicamente el estado del álbum. | `200`, `400`, `404` |
| GET | `/artists/{id}/stats` | Devuelve las estadísticas de un artista. | `200`, `404` |
| PUT | `/albums/{id}` | Actualiza los datos y puede cambiar de artista. Conserva el estado. | `200`, `400`, `404`, `409` |

### Ejemplo de alta de álbum

`POST /api/v1/albums` con `Content-Type: application/json`

```json
{
  "artistId": 1,
  "title": "YHLQMDLG",
  "releaseDate": "2020-02-29",
  "trackCount": 20,
  "type": "STUDIO",
  "status": "RELEASED"
}
```

La respuesta `201 Created` incluye el ID generado, el nombre del artista y la cabecera `Location` con la URL del álbum.

## Reglas de negocio

- `400` si faltan campos obligatorios, hay texto en blanco, el debut está fuera del intervalo entre 1900 y el año actual o el número de canciones es menor que uno.
- `400` si el lanzamiento precede al año de debut del artista, si un álbum publicado tiene fecha futura o si el cambio de estado es inválido.
- `404` si falta el recurso solicitado o si el artista de un álbum no existe.
- `409` si se repite el nombre de un artista, si se repite un título para el mismo artista o si se intenta borrar un artista con álbumes. Los nombres y títulos se comparan ignorando mayúsculas y espacios exteriores.
- Los listados válidos sin coincidencias devuelven `200` con `[]`. Los borrados correctos devuelven `204` con el cuerpo vacío.

## Ampliaciones hechas

- `PATCH` acepta un cuerpo como `{"status":"RELEASED"}`. La secuencia es `DRAFT → RELEASED → ARCHIVED`. Se puede repetir el estado actual.
- Las estadísticas usan Streams para calcular `totalAlbums`, `totalTracks`, `releasedAlbums` y `albumsByType`. Para un artista sin álbumes, los contadores son cero y `albumsByType` es `{}`.
- `PUT /albums/{id}` conserva el estado actual. Si el cuerpo incluye otro estado válido, este se ignora.
- Los filtros `type` y `status` funcionan solos o juntos. Por ejemplo, `/albums?type=STUDIO&status=RELEASED` exige que se cumplan los dos.

## Decisiones

- Los ID los generan los repositorios con `AtomicLong`. Los DTO definen el contrato JSON y los mappers convierten los datos. El servicio aplica las reglas antes de guardar.
- Los repositorios usan `ConcurrentHashMap`. Las operaciones que comprueban duplicados o relaciones comparten un bloqueo en los servicios para que una comprobación y su escritura se ejecuten juntas.
- El reloj de producción usa la zona `Europe/Madrid`. El perfil `test` usa un reloj fijo para que las comprobaciones sean reproducibles.

## Estructura

```text
arrancar.cmd                   # Arranque en Windows con detección del JDK
bruno/                         # Colección de pruebas (43 peticiones)
├── 01 Consultas del catalogo/
├── 02 Recorrido CRUD/
└── environments/              # Entorno Local
docs/
└── PLAN_DESARROLLO.md         # Plan e historial del desarrollo
src/
├── main/java/com/joyfe/music/
│   ├── MusicApiApplication.java
│   ├── config/                # Configuración de Spring (reloj)
│   ├── controller/            # Rutas y respuestas HTTP
│   ├── data/                  # Carga del catálogo de ejemplo al arrancar
│   ├── dto/
│   │   ├── request/           # JSON que recibe la API
│   │   └── response/          # JSON que devuelve la API
│   ├── exception/             # Errores de dominio con su código HTTP
│   ├── mapper/                # Conversión entre DTO y modelos
│   ├── model/                 # Records del catálogo y enums
│   ├── repository/            # Interfaces de acceso a datos
│   │   └── memory/            # Implementación en memoria
│   └── service/               # Reglas de negocio
├── main/resources/            # application.yml y perfiles dev/test
└── test/java/com/joyfe/music/ # Misma estructura de paquetes que main
```

Flujo de una petición: `Controller → Service → Repository`. El servicio usa los mappers para pasar de DTO a modelo y viceversa, y los controladores nunca acceden a los repositorios.

El [plan de desarrollo](docs/PLAN_DESARROLLO.md) recoge los pasos y el historial de implementación. Para ejecutar la compilación y las pruebas en PowerShell, usa `.\mvnw.cmd clean verify`.
