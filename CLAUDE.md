# EGX Staff — Android · Claude Code Context

Control de acceso QR para eventos. Android 8.0+ (minSdk 26), Kotlin, Jetpack Compose, Koin.

## Comandos

```bash
./gradlew assembleDebug          # APK debug
./gradlew assembleRelease        # APK release (requiere key.properties)
./gradlew installDebug           # Deploy a dispositivo conectado
./gradlew test                   # Tests unitarios
./gradlew connectedAndroidTest   # Tests instrumentados (requiere dispositivo)
./gradlew lint                   # Análisis estático
./gradlew clean                  # Limpiar build
```

## Arquitectura

**Clean Architecture** con tres capas por feature. Dependencias unidireccionales:

```
Presentation → Domain ← Data
```

- **Domain**: Kotlin puro — entities, repository interfaces, use cases, errores. Sin imports de Android.
- **Data**: DTOs (Moshi), DataSources (Retrofit), RepositoryImpl.
- **Presentation**: Jetpack Compose + ViewModel con `StateFlow<State>`.

Nunca romper las dependencias de capas. Data no importa Presentation. Domain no importa ni Data ni Presentation.

## Patrón de ViewModels (MVVM-I)

```kotlin
class EventsViewModel(private val fetchEvents: FetchAssignedEventsUseCase) : ViewModel() {

    private val _state = MutableStateFlow(EventsState())
    val state: StateFlow<EventsState> = _state.asStateFlow()

    fun handle(intent: EventsIntent) {
        when (intent) {
            EventsIntent.Appeared -> loadIfNeeded()
            is EventsIntent.QueryChanged -> _state.update { it.copy(query = intent.query) }
        }
    }
}
```

- Estado como **data class** (no propiedades individuales). Compose recompone solo cuando cambia el data class — comparación estructural.
- Intent como sealed class: `LoginIntent`, `EventsIntent`, `ScannerIntent`.
- Método de entrada: siempre `handle(_:)`.
- State con computed props: `val filteredEvents get() = ...`, `val isLoading get() = ...`

## Estructura de un feature

```
feature/<feature>/
├── data/
│   ├── datasource/       # ApiService (Retrofit) + RemoteDataSource + LocalDataSource
│   ├── dto/              # DTOs Moshi (snake_case → camelCase via @Json)
│   └── repository/       # RepositoryImpl
├── domain/
│   ├── model/            # Entities — Kotlin puro
│   ├── repository/       # Interface
│   ├── usecase/          # Un UseCase por operación (operator fun invoke())
│   └── errors/           # DomainErrors
└── presentation/
    ├── <Feature>Intent.kt
    ├── <Feature>State.kt
    ├── <Feature>ViewModel.kt
    └── screen/
        ├── <Feature>Screen.kt
        └── components/
```

## Inyección de dependencias (Koin)

Todo el grafo en `core/di/AppModule.kt`. Tres tipos:

```kotlin
single { ... }      // Singleton (storage, networking, repos)
factory { ... }     // Nueva instancia por resolución (use cases)
viewModel { ... }   // ViewModel con lifecycle de Compose
```

Registrar todo en `appModule`. Arranque en `EGXStaffApp.onCreate()`:

```kotlin
startKoin { androidContext(this@EGXStaffApp); modules(appModule) }
```

Resolución en Composables:

```kotlin
val viewModel: EventsViewModel = koinViewModel()
val scannerViewModel = koinViewModel<ScannerViewModel>(
    parameters = { parametersOf(eventId, sessionId) }
)
```

## Navegación

Dos niveles:

1. **AuthState** (`AppViewModel`) — estado global de autenticación: `Launching | Unauthenticated | Authenticated`
2. **NavHost tipado** (dentro de `Authenticated`) — rutas `@Serializable` en `AppNavGraph`

```kotlin
object Route {
    @Serializable data object Events
    @Serializable data object Sessions
    @Serializable data class Scanner(val eventId: String, val sessionId: String)
}
```

`AppRouter` es un wrapper de `NavHostController` (push, pop, popToRoot).

## Networking

`ApiClient` construye el cliente Retrofit. Cada feature define su `XxxApiService` interface:

```kotlin
@GET("api/v1/scanner/events")
suspend fun getEvents(@Header("Authorization") token: String): Response<BaseResponse<List<EventDTO>>>

// Instanciar:
val service: EventsApiService = apiClient.create()
```

Interceptores en orden: `AuthInterceptor → RetryInterceptor → UnauthorizedInterceptor → HttpLoggingInterceptor`.

Retry: 2 reintentos, backoff 500ms → 1s → 2s (2x multiplier, max 4s). No reintenta 4xx.

## Manejo de sesión

Tres capas de detección de expiración:
1. `LoadSessionUseCase` al launch — compara `tokenExpiresAt` con `System.currentTimeMillis()`
2. `AppRootView` tiene `LifecycleEventObserver` → `ON_RESUME` → `appViewModel.revalidateSession()`
3. `UnauthorizedInterceptor` en 401 → emite a `SessionEvents` (SharedFlow) → `AppViewModel` hace logout

## Convenciones

- Entities y código en inglés
- Strings de usuario y comentarios en español
- `Status` sealed class por ViewModel: `Idle`, `Loading`, `Loaded`, `Failure(message: String)`
- DTOs con `@Json(name = "snake_case")` donde difiere del nombre Kotlin
- ApiService siempre devuelve `Response<BaseResponse<T>>` o `Response<T>` — nunca lanza excepciones directas
- Use cases con `operator fun invoke()` para llamar con sintaxis `useCase(params)`
- Sealed classes con miembros singleton usan `data object`, no `object` (Kotlin 1.9+)
- Clases de estado en capa Presentation llevan `@Immutable` (todos val primitivos) o `@Stable` (contiene `List<T>` o `Date`)
- Sealed classes de estado en Presentation llevan `@Immutable`

## Deuda técnica activa

| Ítem | Prioridad |
|------|-----------|
| Release BASE_URL → URL de producción | Alta |
| Token refresh (actualmente dura ~1 semana) | Media |
