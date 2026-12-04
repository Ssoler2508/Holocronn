# Sustentación · Holocrón Galáctico

Responde las 7 preguntas de la sección 12 del enunciado con archivo y línea del código resultante, en lenguaje simple y breve (cada respuesta debe poder decirse en voz alta en un minuto).

### 1. ¿Cuál es la arquitectura utilizada y cómo están organizadas las capas?

Utilizamos la arquitectura recomendada por Google con tres capas: la capa de UI (pantallas Compose y ViewModels), la capa de datos (StarWarsRepository, StarWarsApiService y StarWarsMappers) y la capa de modelos (`data/model`). El flujo es: las pantallas observan el `uiState` del ViewModel, este llama al repositorio, el repositorio usa el servicio API y los mappers transforman los DTOs a modelos limpios. La inyección depende de `HolocronApp → AppContainer → repositorio compartido`.

**Archivo y línea:** `StarWarsRepository.kt:21-29`, `HolocronApp.kt:7`, `app/build.gradle.kts:48-53`.

---

### 2. ¿Cómo funciona el patrón MVVM en la aplicación y qué es el flujo de datos unidireccional?

El patrón MVVM separa responsabilidades: el Model (repositorios y modelos) maneja los datos, la View (Compose) muestra la interfaz y el ViewModel procesa la entrada del usuario y expone los datos como `StateFlow`. El flujo unidireccional significa que los datos fluyen desde el ViewModel a la View a través de `collectAsStateWithLifecycle`, nunca al revés. La View nunca llama directamente al repositorio.

**Archivo y línea:** `PersonajesViewModel.kt:32`, `PersonajesScreen.kt:34`, `EstadosComunes.kt:14-26`.

---

### 3. ¿Qué son Repository, DTO y Mapper y cómo interactúan?

El `Repository` (StarWarsRepository) es la puerta de entrada a los datos, obteniendo información de la API por medio de Retrofit. Los `DTO` (PersonajeDto, PeliculaDto) son estructuras que reciben los datos crudos de JSON con nombres camelCase y `@SerializedName`. Los `Mapper` (StarWarsMappers) transforman los DTOs a modelos limpios, convirtiendo valores como `"unknown"` o `"1,358"` a `null` o `Double` respectivamente, y manejando la conversión de masa y años de nacimiento.

**Archivo y línea:** `StarWarsMappers.kt:15-58`, `PersonajeDto.kt:5-14`, `DetallePersonaje.kt:3-12`.

---

### 4. ¿Qué estados de UI maneja la pantalla de personajes y cómo se diferencian?

La pantalla maneja estados sellados: `Loading` (mostrando CircularProgressIndicator), `Success` (lista de personajes con paginación, mostrando "Cargar más" si hay más páginas o error de paginación), `Empty` (sin resultados para la búsqueda) y `Error` (mensaje de error con botón Reintentar). La diferencia clave es que `Success` puede convivir con `errorPaginacion` o `cargandoMas`, pero nunca los dos a la vez, gracias a la interfaz sellada.

**Archivo y línea:** `PersonajesUiState.kt`, `PersonajesScreen.kt:90-151`, `PersonajesViewModel.kt:59-100`.

---

### 5. ¿Cómo se manejan las coroutines y la concurrencia en la aplicación?

Usamos `viewModelScope` para ciclo de vida del ViewModel, `launch` para operaciones que actualizan UI y `async` + `awaitAll` para consultas paralelas en el repositorio (obtener planeta y películas al mismo tiempo). `safeCall` relanza `CancellationException` para que la cancelación no se trate como error. Al cargar detalle, usamos `coroutineScope { async ... awaitAll() }` para que si una petición falla, las demás se cancelen y el error llegue a la UI.

**Archivo y línea:** `StarWarsRepository.kt:52-86`, `PersonajesViewModel.kt:116`, `EstadosComunes.kt:14-25`.

---

### 6. ¿Cómo se maneja el error en red y cuáles son los mensajes al usuario?

Se distinguen dos tipos de error: `IOException` (sin internet, tiempo de espera) muestra "Sin conexión. Revisa tu internet e inténtalo de nuevo.", y `HttpException` con código 404 muestra "No encontramos ese registro en el Holocrón.". Cualquier otro error muestra "El servidor tuvo un problema (${code()})." Los mensajes se generan en `aMensajeUsuario()` y se consumen en la UI cuándo el `ViewModel` emite `Error`.

**Archivo y línea:** `EstadosComunes.kt:14-26`, `PersonajesViewModel.kt:129`, `DetalleViewModel.kt:50-51`.

---

### 7. ¿Qué decisión de diseño tomaron ante los IDs inexistentes y los campos "unknown"?

No insertamos datos ficticios (eliminamos el personaje id=17 que se añadía en página 1). Los campos `unknown`, `n/a` o vacío en `mass`, `birth_year` y `gender` se convierten a `null` en los modelos, y la UI los muestra como "Desconocido" usando `?: "Desconocido"`. La obtención del ID siempre viene de la URL (`idDesdeUrl()`), nunca por posición, y se respeta el HTTP 404 como respuesta legítima a recursos que no existen.

**Archivo y línea:** `StarWarsRepository.kt:31-44`, `StarWarsMappers.kt:15-22`, `Personaje.kt:4-5`.