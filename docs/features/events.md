# Feature: Events

Lista los eventos asignados al operador y sus sesiones.

## Endpoint

```
GET /api/v1/scanner/events   (requiere auth)
```

---

## Modelo de dominio

```kotlin
data class Event(
    val id: String,
    val name: String,
    val summary: String,
    val logoUrl: String?,
    val status: EventStatus,        // InProgress, Assigned, Finished
    val sessions: List<EventSession>
)

data class EventSession(
    val id: String,
    val name: String,
    val start: Date,
    val end: Date,
    val accessStart: Date?,
    val accessEnd: Date?
) {
    enum class AccessState { OpenNow, Upcoming, Closed, Unknown }
    fun accessState(): AccessState  // compara now vs accessStart/End
    fun isScannable(): Boolean      // OpenNow || Unknown
}
```

---

## selectedEvent pattern

`EventsState` almacena `selectedEventId: String?` y expone `selectedEvent: Event?` como computed. Al seleccionar un evento en `EventsScreen`, se dispara `EventsIntent.SelectEvent(id)` y se navega a `SessionsScreen`. `SessionsScreen` recibe el mismo `EventsViewModel` y lee `state.selectedEvent` directamente — no duplica estado.

```mermaid
sequenceDiagram
    participant ES as EventsScreen
    participant VM as EventsViewModel
    participant SS as SessionsScreen

    ES->>VM: handle(EventsIntent.SelectEvent(id))
    VM->>VM: _state.update { it.copy(selectedEventId = id) }
    ES->>ES: router.push(Route.Sessions)
    SS->>VM: collectAsState() → state.selectedEvent
    VM-->>SS: Event? derivado de selectedEventId
```

`AppNavGraph` instancia un único `EventsViewModel` compartido entre `EventsScreen` y `SessionsScreen` — ambas usan el mismo `koinViewModel()` porque están en el mismo NavGraph scope.

---

## Funcionalidades

- Búsqueda en tiempo real por nombre y descripción del evento
- Pull-to-refresh — mantiene lista visible mientras recarga (`isRefreshing` separado de `status`)
- Empty state cuando no hay eventos o sesiones
- Estado de error con botón "Reintentar"
- Logout accesible desde `SessionsScreen` sin volver a `EventsScreen`

---

## Archivos clave

| Archivo | Responsabilidad |
|---------|-----------------|
| `events/domain/model/Event.kt` | Entidad de evento |
| `events/domain/model/EventSession.kt` | Sesión con `accessState()` y `isScannable()` |
| `events/domain/usecase/FetchAssignedEventsUseCase.kt` | Carga eventos del backend |
| `events/data/repository/EventsRepositoryImpl.kt` | Mapping DTO → Entity |
| `events/presentation/EventsState.kt` | State con `selectedEvent`, `filteredEvents` computed |
| `events/presentation/EventsViewModel.kt` | Intents, carga, búsqueda |
| `events/presentation/screen/EventsScreen.kt` | Lista de eventos |
| `events/presentation/screen/SessionsScreen.kt` | Lista de sesiones del evento seleccionado |
