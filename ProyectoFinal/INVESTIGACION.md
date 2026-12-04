# Investigación · Holocrón Galáctico

## Tema 1 — Arquitectura de Google

Google propone organizar las aplicaciones Android principalmente en tres capas: la capa de UI, encargada de mostrar la información y recibir las acciones del usuario; la capa de datos, que se ocupa de obtener y gestionar esa información; y la capa de dominio opcional, que sirve para manejar operaciones más complejas o que se utilizan en diferentes partes de la aplicación. En nuestro proyecto, los modelos con la información organizada se encuentran en `data/model`.

La fuente única de verdad permite controlar cuál es la información actualizada y qué componente tiene permiso para modificarla. En el Holocrón Galáctico, SWAPI proporciona los datos de los personajes, el repositorio se encarga de centralizar su acceso y cada ViewModel administra la información que necesita mostrar su respectiva pantalla.

```text
UI: pantallas Compose → ViewModels → StarWarsRepository
Datos: StarWarsRepository → StarWarsApiService → SWAPI
       StarWarsRepository → StarWarsMappers → modelos limpios
Inyección: HolocronApp → AppContainer → repositorio compartido
```

### Fuentes

- [Guía de arquitectura de aplicaciones](https://developer.android.com/topic/architecture): Documentación oficial de Google sobre las capas recomendadas.
- [Capa de datos](https://developer.android.com/topic/architecture/data-layer): Referencia a la capa de datos en la arquitectura de Android.

---

## Tema 2 — MVVM y flujo de datos unidireccional

En el patrón MVVM, el Model contiene los modelos y el repositorio que manejan la información de la aplicación. La View corresponde a las funciones composables que muestran los datos y reciben las acciones del usuario. Por su parte, el ViewModel se encarga de procesar esas acciones, realizar las consultas necesarias y entregar los datos que la interfaz debe mostrar.

Por ejemplo, en `PersonajesScreen`, cuando el usuario presiona el botón Buscar, se ejecuta el método `buscar`. El ViewModel actualiza su flujo de datos y la pantalla recibe los cambios mediante `collectAsStateWithLifecycle`. Al utilizar `StateFlow`, evitamos que la pantalla pueda modificar directamente la lista de personajes, cambiar la paginación o mostrar un estado de éxito mientras todavía se está realizando una consulta. De esta manera, el ViewModel mantiene el control de los estados y de la información que se muestra.

Cuando el dispositivo gira, Android vuelve a crear la Activity y su composición. Sin embargo, la instancia del ViewModel se mantiene durante ese cambio de configuración, por lo que la nueva pantalla puede recuperar el último estado disponible al volver a observar el flujo.

### Fuentes

- [Capa de UI y flujo unidireccional](https://developer.android.com/topic/architecture/ui-layer): Guía oficial sobre cómo la capa de UI consuma datos del ViewModel.
- [ViewModel](https://developer.android.com/topic/libraries/architecture/viewmodel): Documentación oficial de ViewModel y supervivencia en configuración.

---

## Tema 3 — Repository, DTO y mapper

`StarWarsRepository` funciona como intermediario entre la aplicación y las fuentes de datos. Ofrece métodos como `obtenerDetalle` y se encarga de consultar el personaje, obtener la información relacionada y transformar los resultados. Si en algún momento cambia la API, será necesario adaptar los DTO, los endpoints y los mappers al nuevo servicio. Mientras se mantengan las mismas operaciones del repositorio, los ViewModels no tendrán que modificarse.

Un DTO es una estructura que representa los datos que recibimos desde una petición HTTP. Por ejemplo, `PersonajeDto.mass` recibe la masa como texto, con valores como `"77"`, `"unknown"` o `"1,358"`. En cambio, dentro de `DetallePersonaje.masaKg`, esos mismos valores se convierten en `77.0`, `null` y `1358.0`, respectivamente. Esta conversión se realiza en `StarWarsMappers`, evitando tener que repetir el mismo proceso en diferentes partes de la aplicación. Así, Compose recibe los datos ya organizados y solamente debe encargarse de mostrarlos correctamente, incluyendo las unidades o los casos en los que no existe información.

### Fuentes

- [Responsabilidades de la capa de datos](https://developer.android.com/topic/architecture/data-layer): Documentación oficial sobre la capa de datos en Android.
- [Retrofit](https://square.github.io/retrofit/): Documentación oficial de Retrofit para consumir APIs REST.

---

## Tema 4 — Modelado de estados de UI

Una interfaz sellada permite definir los diferentes estados que puede tener una pantalla y establecer qué información corresponde a cada uno. Una ventaja es que Kotlin puede verificar que todos esos estados estén contemplados cuando se utiliza `when` para mostrarlos. Esto ayuda a evitar problemas que podrían aparecer al utilizar varios booleanos independientes, ya que podrían producirse situaciones contradictorias, como mostrar un error general y al mismo tiempo indicar que la pantalla está cargando por primera vez.

En la pantalla de Personajes podemos tener diferentes estados: cargando información, mostrando un error general, sin resultados para una búsqueda o mostrando los personajes correctamente. El estado de éxito también contempla otros escenarios, como tener personajes con más páginas disponibles, haber llegado al final de la lista, obtener resultados de una búsqueda, estar cargando una página adicional o presentar un error durante la paginación sin perder los personajes que ya se habían cargado.

La interfaz sellada permite diferenciar los errores generales de los estados en los que todavía tenemos información disponible. Dentro de `Success`, los cambios realizados por `cargarMas` permiten controlar que el indicador de carga de nuevas páginas y el mensaje de error de paginación no se muestren al mismo tiempo.

### Fuentes

- [Producción y representación del estado de UI](https://developer.android.com/topic/architecture/ui-layer): Guía oficial sobre la producción de estados en la capa de UI.
- [Clases e interfaces selladas en Kotlin](https://kotlinlang.org/docs/sealed-classes.html): Referencia oficial sobre clases selladas en Kotlin.

---

## Tema 5 — Coroutines y concurrencia estructurada

Las coroutines hijas se ejecutan dentro de un alcance que controla cuánto tiempo pueden permanecer activas. Por ejemplo, `viewModelScope` se encarga de cancelar las tareas cuando el ViewModel deja de existir. En el método `obtenerDetalle`, utilizamos `coroutineScope` para esperar a que terminen las tareas hijas y, si alguna falla, cancelar las demás que todavía estén ejecutándose.

Desde el ViewModel utilizo `launch` para iniciar operaciones que posteriormente actualizan el estado de la pantalla. En el repositorio utilizo `async` porque necesito ejecutar varias consultas y recuperar sus resultados mediante `await` y `awaitAll`, como ocurre al obtener el nombre del planeta y los títulos relacionados.

En el caso de Luke, si realizáramos seis solicitudes una después de otra y cada una tardara 300 ms, el tiempo total sería aproximadamente 1.800 ms. En cambio, al utilizar concurrencia, primero esperamos unos 300 ms para obtener el personaje y sus relaciones. Después podemos realizar las otras cinco solicitudes al mismo tiempo, por lo que tardarían aproximadamente otros 300 ms en un escenario ideal. Esto nos daría un tiempo total cercano a 600 ms, aunque en la práctica puede variar dependiendo de la conexión y de los tiempos de respuesta del servidor.

Por último, `safeCall` vuelve a lanzar `CancellationException` para permitir que Kotlin gestione correctamente la cancelación de las coroutines. Si la convirtiera en un `Result.failure`, podríamos tratar una cancelación normal como si fuera un error y terminar mostrando un mensaje innecesario en la interfaz.

### Fuentes

- [Coroutines en Android](https://developer.android.com/kotlin/coroutines): Guía oficial sobre coroutines en el desarrollo Android.
- [Buenas prácticas de coroutines](https://developer.android.com/kotlin/coroutines/coroutines-best-practices): Mejores prácticas para el uso de coroutines.
- [Composición de funciones suspendibles y concurrencia estructurada](https://kotlinlang.org/docs/composing-suspending-functions.html): Referencia oficial sobre funciones suspendibles en Kotlin.

---

## Tema 6 — Manejo de errores en red

Una `IOException` ocurre cuando se presenta algún problema al intentar comunicarse con el servidor o leer los datos recibidos. Por ejemplo, `UnknownHostException` puede aparecer cuando no hay conexión a internet o no se puede resolver el servidor, mientras que `SocketTimeoutException` ocurre cuando una conexión supera el tiempo de espera establecido.

Por otro lado, `HttpException` indica que se recibió una respuesta HTTP, pero el servidor respondió con un código de error. Un ejemplo es consultar `people/17/`, que devuelve un error 404 cuando el recurso solicitado no existe.

En nuestro proyecto, el repositorio utiliza `Result<T>` para manejar los posibles resultados de las operaciones. Luego, el ViewModel puede utilizar `fold` para identificar si la consulta fue exitosa o presentó algún problema y actualizar el estado de la pantalla según corresponda. Esto también permite conservar la lista de personajes cuando el error ocurre únicamente al intentar cargar una página adicional.

Para mantener los mensajes de error organizados y evitar repetirlos en diferentes partes del código, utilizamos `aMensajeUsuario`, que se encarga de convertir los errores técnicos en mensajes fáciles de entender:

- Sin internet: «Sin conexión. Revisa tu internet e inténtalo de nuevo.»
- Recurso inexistente: «No encontramos ese registro en el Holocrón.»
- Servidor 5xx: «El servidor tuvo un problema. Inténtalo de nuevo.»

### Fuentes

- [Retrofit](https://square.github.io/retrofit/): Documentación oficial sobre manejo de excepciones HTTP.
- [Coroutines en Android](https://developer.android.com/kotlin/coroutines): Guía oficial sobre manejo de coroutines y cancelación.