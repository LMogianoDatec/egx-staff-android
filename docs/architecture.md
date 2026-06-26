# Arquitectura

## Capas

Clean Architecture estricta. Dependencias unidireccionales: Presentation → Domain ← Data.

```mermaid
flowchart TD
    subgraph Presentation
        C[Jetpack Compose] <--> VM["ViewModel (StateFlow)"]
    end
    subgraph Domain
        UC[Use Cases] --- E[Entities]
        UC --- R[Repository interfaces]
        UC --- DE[Domain Errors]
    end
    subgraph Data
        RI[RepositoryImpl] --- RDS[RemoteDataSource]
        RI --- LDS[LocalDataSource]
        RDS --- API[Retrofit ApiService]
        LDS --- SS[SecureStorage]
    end

    Presentation -->|usa| Domain
    Data -->|implementa| Domain
```

**Regla absoluta:** Domain no importa Android SDK. Data no importa Presentation.

---

## AuthState — estado de autenticación global

```mermaid
stateDiagram-v2
    [*] --> Launching
    Launching --> Unauthenticated : sesión nil o expirada
    Launching --> Authenticated : sesión válida
    Authenticated --> Unauthenticated : logout / 401 / expiración en resume
```

`AuthState` vive en `AppViewModel`. `AppRootView` observa `appPhase` como `StateFlow` y renderiza `LoginScreen` o `AppNavGraph`. Detalles del flujo de expiración en [docs/features/auth.md](features/auth.md).

---

## Patrón de ViewModels (MVVM-I)

State como `data class` con computed properties. Intent como sealed class. Un único método de entrada `handle()`.

```kotlin
// State
data class EventsState(
    val status: EventsStatus = EventsStatus.Idle,
    val events: List<Event> = emptyList(),
    val query: String = "",
    val selectedEventId: String? = null
) {
    val selectedEvent: Event? get() = events.find { it.id == selectedEventId }
    val filteredEvents: List<Event> get() = if (query.isBlank()) events
        else events.filter { it.name.contains(query, ignoreCase = true) }
    val isLoading: Boolean get() = status is EventsStatus.Loading
}

// ViewModel
class EventsViewModel(private val fetchEvents: FetchAssignedEventsUseCase) : ViewModel() {
    private val _state = MutableStateFlow(EventsState())
    val state: StateFlow<EventsState> = _state.asStateFlow()

    fun handle(intent: EventsIntent) = when (intent) {
        EventsIntent.Appeared -> loadIfNeeded()
        EventsIntent.Refresh  -> refresh()
        is EventsIntent.QueryChanged -> _state.update { it.copy(query = intent.query) }
    }
}
```

**Por qué `data class` y no propiedades individuales:** Compose recompone por scope — solo se recompone el bloque que leyó la propiedad que cambió. La comparación estructural de `data class` evita recomposiciones innecesarias. Ver [ADR 001](adr/001-data-class-state.md).

**Estabilidad de Compose (`@Immutable` / `@Stable`):** Todas las clases de estado y sealed classes de presentación llevan anotaciones de estabilidad para que Compose pueda saltarse recomposiciones innecesarias.

```kotlin
// Sealed class con todos los campos val/primitivos → @Immutable
@Immutable
sealed class EventsStatus {
    data object Idle : EventsStatus()       // data object (Kotlin 1.9+) — equals/hashCode/toString correctos
    data object Loading : EventsStatus()
    data class Failure(val message: String) : EventsStatus()
}

// data class con List<T> (inferencia inestable) → @Stable
@Stable
data class EventsState(val events: List<Event> = emptyList(), ...)

// data class con solo primitivos/sealed @Immutable → @Immutable
@Immutable
data class LoginState(val deviceName: String = "", val password: String = "", ...)
```

Regla: `@Immutable` cuando todos los campos son primitivos o tipos también `@Immutable`. `@Stable` cuando hay `List<T>` o tipos con `Date`.

---

## Navegación

Dos niveles independientes:

**Nivel 1 — AuthState** (autenticación global):

```mermaid
stateDiagram-v2
    [*] --> Launching
    Launching --> Unauthenticated
    Launching --> Authenticated
    Unauthenticated --> Authenticated : login exitoso
    Authenticated --> Unauthenticated : logout / sesión expirada
```

**Nivel 2 — NavHost tipado** (dentro de `Authenticated`):

```mermaid
flowchart LR
    E[EventsScreen\nstartDestination] -->|push Sessions| S[SessionsScreen]
    S -->|push Scanner| SC[ScannerScreen]
```

```kotlin
object Route {
    @Serializable data object Events
    @Serializable data object Sessions
    @Serializable data class Scanner(val eventId: String, val sessionId: String)
}
```

`AppRouter` es un wrapper de `NavHostController` con `push()`, `pop()`, `popToRoot()`. Ver [ADR 003](adr/003-typed-serializable-routes.md).

---

## Inyección de dependencias (Koin)

Un solo módulo `appModule` en `core/di/AppModule.kt`. Ver [ADR 004](adr/004-koin-di.md).

```mermaid
flowchart TD
    App[EGXStaffApp.onCreate\nstartKoin] --> SS[SecureStorage\nsingle]
    App --> AC[ApiClient\nsingle]
    SS --> AI[AuthInterceptor]
    AI --> AC
    AC --> AR[AuthRepository\nsingle]
    AC --> ER[EventsRepository\nsingle]
    AC --> SR[ScannerRepository\nsingle]
    AR --> AVM[AppViewModel\nviewModel]
    AR --> LVM[LoginViewModel\nviewModel]
    ER --> EVM[EventsViewModel\nviewModel]
    SR --> SCVM[ScannerViewModel\nviewModel]
```

```kotlin
// Resolución en Composables:
val viewModel: EventsViewModel = koinViewModel()
val scannerVm = koinViewModel<ScannerViewModel>(parameters = { parametersOf(eventId, sessionId) })
```

---

## Archivos clave

| Archivo | Responsabilidad |
|---------|-----------------|
| `app/AuthState.kt` | Estado global de autenticación |
| `app/AppViewModel.kt` | Session bootstrap, revalidación, logout |
| `app/AppRootView.kt` | Renderiza según AuthState + LifecycleObserver |
| `core/di/AppModule.kt` | Grafo Koin completo |
| `core/navigation/AppNavGraph.kt` | NavHost con rutas tipadas |
| `core/navigation/AppRouter.kt` | Wrapper de NavHostController |
| `core/networking/ApiClient.kt` | Retrofit + OkHttp + interceptores |
| `core/storage/SecureStorage.kt` | EncryptedSharedPreferences |
