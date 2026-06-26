# 004: Koin como framework de DI (no Hilt, no manual)

## Status: Accepted

## Decisión

El proyecto usa **Koin** para inyección de dependencias en lugar de Hilt (Android's recommended DI) o un ServiceLocator manual.

```kotlin
// Definición (AppModule.kt):
val appModule = module {
    single { SecureStorage(androidContext()) }
    single { AuthInterceptor(get()) }
    single { ApiClient(get(), get()) }
    factory { LoginUseCase(get()) }
    viewModel { LoginViewModel(get()) }
}

// Arranque (EGXStaffApp.onCreate):
startKoin { androidContext(this@EGXStaffApp); modules(appModule) }

// Resolución en Composable:
val viewModel: EventsViewModel = koinViewModel()
```

## Contexto

Tres opciones evaluadas:

| Opción | Pros | Contras |
|--------|------|---------|
| **Hilt** | Recomendado por Google; verificación en compile time | Requiere `@AndroidEntryPoint` en Activity, `@HiltViewModel` en VMs, `@Inject` en constructores — acoplamiento alto |
| **Koin** | Declarativo, sin anotaciones, legible; verificación lazy en runtime | Errores de DI se detectan en runtime, no en compilación |
| **Manual (ServiceLocator)** | Control total, cero framework | Boilerplate alto; Koin hace esto por nosotros |

Hilt fue descartado porque su verificación en compile time tiene un costo: requiere anotaciones en `Application`, `Activity`, y cada clase inyectable. En un proyecto con un solo módulo Gradle y equipo pequeño, el overhead de Hilt no justifica el beneficio.

Koin tiene errores en runtime (si olvidás registrar algo, falla al resolver), pero el grafo completo se testea en el primer launch. En la práctica, los errores de DI se detectan en desarrollo, no en producción.

**Comparación con iOS:** iOS usa un `ServiceLocator` manual estilo GetIt. Koin es conceptualmente lo mismo pero con más ergonomía — mismo modelo mental para el equipo.

## Consecuencias

- **Positivo**: Sin anotaciones en el código de producción — las clases de dominio no saben que están siendo inyectadas.
- **Positivo**: El grafo de DI vive en un solo lugar (`AppModule.kt`) — fácil de auditar.
- **Positivo**: `viewModel { }` integra con Compose lifecycle automáticamente.
- **Positivo**: Misma convención conceptual que el iOS (`single` ≈ `registerLazySingleton`, `factory` ≈ `registerFactory`).
- **Negativo**: Errores de DI son en runtime — un módulo mal configurado se detecta al navegar al screen, no al compilar.
- **Negativo**: Koin es una dependencia más — si el proyecto necesita módulos Gradle separados en el futuro, Hilt escala mejor.
