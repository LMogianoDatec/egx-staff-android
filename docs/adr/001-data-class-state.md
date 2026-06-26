# 001: State como data class (no propiedades individuales de StateFlow)

## Status: Accepted

## Decisión

Los ViewModels exponen un único `StateFlow<XState>` donde `XState` es un `data class`, en lugar de múltiples `StateFlow` individuales por propiedad.

```kotlin
// Patrón adoptado:
data class EventsState(
    val status: EventsStatus = EventsStatus.Idle,
    val events: List<Event> = emptyList(),
    val query: String = ""
) {
    val filteredEvents: List<Event> get() = ...
    val isLoading: Boolean get() = status is EventsStatus.Loading
}

private val _state = MutableStateFlow(EventsState())
val state: StateFlow<EventsState> = _state.asStateFlow()

// Patrón descartado:
private val _events = MutableStateFlow<List<Event>>(emptyList())
private val _status = MutableStateFlow<EventsStatus>(EventsStatus.Idle)
private val _query = MutableStateFlow("")
```

## Contexto

Hay dos escuelas en Android MVVM:

1. **Propiedades individuales**: cada pieza de estado como `StateFlow` separado. Fácil de actualizar en aislamiento.
2. **Data class unificado**: todo el estado en un objeto que se reemplaza con `copy()`.

Compose recompone por scope — solo el `@Composable` que leyó `state.events` se recompone cuando `events` cambia. La comparación estructural de `data class` garantiza que si se copia el objeto con el mismo valor, Compose no recompone. Computed properties (`val filteredEvents get() = ...`) son gratuitas — se recalculan en el scope que las lee.

Con propiedades individuales, para hacer un update "atómico" de múltiples propiedades simultáneamente se necesita `combine()` — más complejo.

**Nota iOS:** El proyecto iOS tomó la decisión opuesta — propiedades planas directas en el `@Observable` ViewModel. Eso es correcto para `@Observable` de Swift (que trackea a nivel de stored property individual). En Android, el equivalente correcto es `data class` + `StateFlow`.

## Consecuencias

- **Positivo**: Un solo punto de verdad por ViewModel — fácil de razonar sobre el estado completo.
- **Positivo**: Updates atómicos con `_state.update { it.copy(...) }` — no hay estados intermedios inconsistentes.
- **Positivo**: Computed properties gratis — no hay `StateFlow` derivados adicionales.
- **Positivo**: Idiomático en la comunidad Android — fácil de entender para nuevos devs.
- **Negativo**: Más boilerplate al crear el data class inicial.
- **Negativo**: Un `copy()` crea un nuevo objeto aunque solo cambió un campo — costo mínimo en objetos pequeños.
