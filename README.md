# Holocrón Galáctico

## Fuente de datos

La aplicación consulta **SWAPI** en [https://swapi.dev/api/](https://swapi.dev/api/). Las pruebas documentadas aquí se realizaron sobre sus recursos de personas (`people`) y películas (`films`). También se puede usar el espejo [https://swapi.py4e.com/api/](https://swapi.py4e.com/api/) cambiando una sola línea en `RetrofitClient.kt`.

## Respuestas observadas

### Personas

La consulta a [`/people/`](https://swapi.dev/api/people/) devuelve un objeto paginado con `count`, `next`, `previous` y `results`. En la primera respuesta se reportan 82 personajes y 10 elementos en `results`; `next` apunta a la segunda página. En la [página 9](https://swapi.dev/api/people/?page=9) quedan dos personajes y `next` es `null`, señal de que no hay más páginas.

La búsqueda se realiza con el parámetro `search`:

- [`search=sky`](https://swapi.dev/api/people/?search=sky) encuentra a Luke Skywalker, Anakin Skywalker y Shmi Skywalker.
- [`search=xyz`](https://swapi.dev/api/people/?search=xyz) responde correctamente, pero sin coincidencias: `count` es 0, `next` y `previous` son `null`, y `results` está vacío.

### Estructura de los personajes

Los registros incluyen datos como `name`, `height`, `mass`, `hair_color`, `skin_color`, `eye_color`, `birth_year` y `gender`, además de sus relaciones y metadatos (`homeworld`, `films`, `species`, `vehicles`, `starships`, `created`, `edited` y `url`).

Hay que tener en cuenta que:

- `height` llega como texto; por ejemplo, `"172"`, no como número JSON.
- `homeworld` contiene la URL del planeta y `films` contiene una lista de URLs de películas. Son enlaces a recursos, no IDs numéricos directos.
- No existe una propiedad `id` independiente. El identificador se obtiene del último segmento de `url`; por ejemplo, `/people/1/` corresponde a Luke Skywalker.

### IDs y recursos inexistentes

La consulta a [`/people/17/`](https://swapi.dev/api/people/17/) produce HTTP 404 y la respuesta `{"detail":"Not found."}`. Esto evidencia que no se debe asumir que todos los IDs consecutivos corresponden a un personaje disponible.

### Orden de las películas

La respuesta de [`/films/`](https://swapi.dev/api/films/) incluye seis películas en orden de estreno: sus `episode_id` aparecen como 4, 5, 6, 1, 2 y 3. Por eso, para presentarlas en orden cronológico de episodio, se ordenan por ese campo y se muestran del episodio 1 al 6. La primera película de la respuesta es *A New Hope* (`episode_id: 4`, estreno: 1977-05-25).

## Evidencia de las consultas

Las capturas siguientes corresponden a las respuestas observadas en SWAPI:

<details>
<summary>Consulta inicial: paginación y total de personas</summary>
<img src="ProyectoFinal/screenshots/people-paginacion-inicial.png" alt="Respuesta inicial de people: 82 registros y enlace a la página 2" width="900">
</details>

<details>
<summary>Página 9: dos personas y fin de la paginación</summary>
<img src="ProyectoFinal/screenshots/people-ultima-pagina.png" alt="Respuesta de people en la página 9 con next nulo" width="900">
</details>

<details>
<summary>Búsqueda sky: tres personajes encontrados</summary>
<img src="ProyectoFinal/screenshots/busqueda-sky.png" alt="Resultados de la búsqueda sky" width="900">
</details>

<details>
<summary>Búsqueda xyz: respuesta sin coincidencias</summary>
<img src="ProyectoFinal/screenshots/api-busqueda-vacia.png" alt="Respuesta vacía para la búsqueda xyz" width="900">
</details>

<details>
<summary>people/1: recurso Luke Skywalker</summary>
<img src="ProyectoFinal/screenshots/personaje-luke-id-1.png" alt="Respuesta del recurso people/1" width="900">
</details>

<details>
<summary>people/17: respuesta HTTP 404</summary>
<img src="ProyectoFinal/screenshots/api-404.png" alt="Error 404 al consultar people/17" width="900">
</details>

<details>
<summary>Películas: orden recibido desde SWAPI</summary>
<img src="ProyectoFinal/screenshots/peliculas-orden-respuesta.png" alt="Lista de películas en orden de estreno" width="900">
</details>

## Contrato de la API

### Tabla de campos de `people`

| Campo | Tipo y ejemplo en JSON | Tipo en modelo |
|---------|----------------------|----------------|
| `id` | entero, ej. `1` (último segmento de `url`) | `Int` (en `Personaje.id`) |
| `name` | cadena, ej. `"Luke Skywalker"` | `String` (en `Personaje.nombre`) |
| `height` | texto, ej. `"172"` | `String?` (en `PersonajeDto.height`) |
| `mass` | texto, ej. `"77"`, `"unknown"` o `"1,358"` | `String?` (en `PersonajeDto.mass`) |
| `birth_year` | texto, ej. `"1991"` | `String?` (en `PersonajeDto.birthYear`) |
| `gender` | cadena, ej. `"Male"` | `String?` (en `Personaje.genero`) |
| `homeworld` | URL, ej. `"http://swapi.dev/api/planets/1/"` | `String` (en `PersonajeDto.homeworld`) |
| `films` | lista de URLs, ej. `["http://swapi.dev/api/films/1/"]` | `List<String>` (en `PersonajeDto.films`) |

### ¿Qué devuelve `page=9` en `next` y qué implica para "Cargar más"?

La consulta `GET people/?page=9` devuelve `next: null`, lo que indica que no hay más páginas disponibles. En la implementación, `cargarMas()` verifica `hayMas` antes de permitir cargar la siguiente página, y cuando `next` es `null`, el botón "Cargar más" se oculta automáticamente.

### HTTP de `people/17/` y conclusión sobre los ids

La consulta a [`/people/17/`](https://swapi.dev/api/people/17/) produce HTTP 404. Esto confirma que no todos los IDs consecutivos tienen un personaje asignado. La aplicación obtiene el ID del último segmento de `url`, y los IDs vacíos o inexistentes deben manejarse como errores 404 en lugar de asumir que existen.

### Orden de `films/` y orden mostrado

La respuesta de [`/films/`](https://swapi.dev/api/films/) trae 6 películas con `episode_id: 4, 5, 6, 1, 2, 3`. La aplicación las ordena por `episodio` para mostrarlas del 1 al 6 (orden cronológico), aunque la API las devuelve ordenadas por fecha de estreno.

### API usada

- **swapi.dev**: endpoint principal (línea base por defecto en `RetrofitClient.kt`).
- **swapi.py4e.com**: espejo alternativo. Para usarlo, cambiar `BASE_URL` en `RetrofitClient.kt` de `"https://swapi.dev/api/"` a `"https://swapi.py4e.com/api/"`.

Referencia al `EvidenciasAPI.docx` con las capturas `api-404.png` y `api-busqueda-vacia.png`, y enlaces a los demás `.md`.

## Video de entrega

[Ver video de demostración](./ProyectoFinal/screenshots/Video-Holocron-Galactico.mp4)
