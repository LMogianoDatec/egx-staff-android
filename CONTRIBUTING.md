# Cómo agregar un feature

Todos los features siguen el mismo patrón. Ejemplo: agregar feature `Tickets`.

---

## 1. Estructura de carpetas

```
feature/tickets/
├── data/
│   ├── datasource/
│   │   ├── TicketsApiService.kt          # Retrofit interface
│   │   └── TicketsRemoteDataSource.kt    # Wrappea el ApiService + manejo de errores
│   ├── dto/
│   │   └── TicketDTO.kt                  # @Json(name = "snake_case") donde aplique
│   └── repository/
│       └── TicketsRepositoryImpl.kt      # Implementa TicketsRepository
├── domain/
│   ├── model/
│   │   └── Ticket.kt                     # Data class — Kotlin puro, sin Android imports
│   ├── repository/
│   │   └── TicketsRepository.kt          # Interface
│   ├── usecase/
│   │   └── FetchTicketsUseCase.kt        # operator fun invoke()
│   └── errors/
│       └── TicketsError.kt               # sealed class : Exception()
└── presentation/
    ├── TicketsIntent.kt                  # sealed class
    ├── TicketsState.kt                   # data class con computed props
    ├── TicketsViewModel.kt               # ViewModel(useCase)
    └── screen/
        ├── TicketsScreen.kt
        └── components/
```

---

## 2. Orden de implementación (Domain primero)

1. **Domain** — `Ticket` entity, `TicketsRepository` interface, `FetchTicketsUseCase`
2. **Data** — `TicketDTO` con `@Json`, `TicketsApiService` (Retrofit), `TicketsRemoteDataSource`, `TicketsRepositoryImpl`
3. **Presentation** — `TicketsState`, `TicketsIntent`, `TicketsViewModel`
4. **Screen** — `TicketsScreen` + componentes
5. **DI** — registrar en `AppModule`
6. **Ruta** — agregar en `Route` y `AppNavGraph`

---

## 3. Registrar en AppModule

En `core/di/AppModule.kt`:

```kotlin
// ApiService
single { apiClient.create<TicketsApiService>() }

// DataSource + Repository
single { TicketsRemoteDataSource(get()) }
single<TicketsRepository> { TicketsRepositoryImpl(get()) }

// UseCase
factory { FetchTicketsUseCase(get()) }

// ViewModel
viewModel { TicketsViewModel(get()) }
```

---

## 4. Agregar ruta

En `core/navigation/Route.kt`:

```kotlin
object Route {
    @Serializable data object Events
    @Serializable data object Sessions
    @Serializable data class Scanner(val eventId: String, val sessionId: String)
    @Serializable data object Tickets   // agregar aquí
}
```

En `core/navigation/AppNavGraph.kt`:

```kotlin
composable<Route.Tickets> {
    val viewModel: TicketsViewModel = koinViewModel()
    TicketsScreen(viewModel = viewModel, router = router)
}
```

---

## Checklist

- [ ] Domain no importa `android.*` ni `com.datec.*` de otras capas
- [ ] DTOs usan `@Json(name = "...")` para campos snake_case
- [ ] RepositoryImpl mapea DTOs a Entities — la Presentation nunca ve DTOs
- [ ] State es un `data class` con computed properties (no `StateFlow` individuales)
- [ ] ViewModel usa `handle(intent)` como único punto de entrada desde el Screen
- [ ] ApiService registrado como `single`, UseCase como `factory`, ViewModel como `viewModel`
- [ ] Nada lanza excepciones hacia la Presentation — mapear a `Failure` sealed class

---

## Convenciones de naming

| Tipo | Convención | Ejemplo |
|------|-----------|---------|
| Entities | Sustantivos en inglés | `Ticket`, `Attendee` |
| Use Cases | Verbo + sustantivo | `FetchTicketsUseCase` |
| Repository interface | Sustantivo + Repository | `TicketsRepository` |
| Repository impl | Protocol + Impl | `TicketsRepositoryImpl` |
| ViewModel | Feature + ViewModel | `TicketsViewModel` |
| Intent sealed class | Feature + Intent | `TicketsIntent` |
| State data class | Feature + State | `TicketsState` |

Strings de usuario y comentarios en español. Código en inglés.

---

## Comparación rápida con iOS

| Aspecto | Android | iOS |
|---------|---------|-----|
| DI | Koin (`single`, `factory`, `viewModel`) | ServiceLocator (`sl.register*`) |
| State | `data class` + `StateFlow` | Propiedades planas en `@Observable` |
| Navigation | `@Serializable` routes + NavHost | `enum Route` + `[Route]` stack |
| Storage | `EncryptedSharedPreferences` | Keychain (SecItem) |
| Networking | Retrofit + OkHttp + Moshi | URLSession + Endpoint builder |
| Camera | CameraX + ML Kit | AVFoundation |
| Images | Coil | CachedAsyncImage (custom) |
