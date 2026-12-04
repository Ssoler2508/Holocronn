# PROGRESO - Holocrón Galáctico

## Fase 1 — Corregir el código
- [x] Corregido `!!` en PersonajesViewModel.kt (reemplazado por `?.let`)
- [x] Eliminado personaje falso (id=17) de StarWarsRepository.kt
- [x] Quitado try/catch de async en obtenerDetalle
- [x] Actualizado cargarMas() con distinctBy { it.id } y ensureActive()
- [x] Actualizado buscar() con ensureActive()
- [x] Actualizado reintentar() sin !! 
- [x] Movido UiState a archivos separados (PersonajesUiState.kt, DetalleUiState.kt, PeliculasUiState.kt)
- [x] Actualizado Factories a viewModelFactory { initializer { ... } } en los 3 ViewModels, quitado @Suppress("UNCHECKED_CAST")
- [x] Alineado todas las dependencias lifecycle a versión 2.11.0
- [x] DTOs con @SerializedName y propiedades camelCase
- [x] Mappers que convierten "unknown"/"n/a"/vacío → null
- [x] genero nullable en modelos Personaje y DetallePersonaje
- [x] PersonajesScreen y DetalleScreen actualizados para campos nullable
- [x] Tests: StarWarsMappersTest.kt con 11 tests, removidos ExampleTest
- [x] Capturas en screenshots/ con nombres obligatorios (api-404.png, api-busqueda-vacia.png)

## Fase 2 — EvidenciasAPI.docx y datos de la API
- [x] Estructura de evidencias con 7 capturas y observaciones
- [x] Tabla "Hallazgos → decisión de diseño" añadida
- [x] EvidenciasAPI.docx en la raíz verificado

## Fase 3 — INVESTIGACION.md
- [x] 6 temas completados, ≤250 palabras c/u, fuente oficial en cada uno, conectado con clases del código

## Fase 4 — README.md y SUSTENTACION.md
- [x] README.md con contrato de API, arquitectura, y referencia a evidencias
- [x] SUSTENTACION.md con 7 preguntas respondidas con líneas de código del resultado

## Fase 5 — Pruebas y video (solicitado)
- [ ] No ejecutado (emulador no disponible)