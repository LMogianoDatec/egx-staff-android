# Networking

## ApiClient

`ApiClient` en `core/networking/` construye el cliente Retrofit compartido. Cada feature define su propia interface `ApiService`.

```kotlin
// Crear instancia de un servicio:
val service: EventsApiService = apiClient.create()

// Ejemplo de ApiService:
interface EventsApiService {
    @GET("api/v1/scanner/events")
    suspend fun getEvents(): Response<BaseResponse<List<EventDTO>>>
}
```

Stack: **Retrofit 3.0** + **OkHttp 5.x** + **Moshi 1.15** con `KotlinJsonAdapterFactory`.

Configuración: `keyDecodingStrategy` no existe en Moshi — los DTOs usan `@Json(name = "snake_case")` donde el nombre Kotlin difiere del JSON.

---

## Cadena de interceptores

```mermaid
flowchart LR
    Req[Request] --> AI[AuthInterceptor\ninyecta Bearer token]
    AI --> RI[RetryInterceptor\nbackoff exponencial]
    RI --> UI[UnauthorizedInterceptor\n401 → SessionEvents]
    UI --> LI[HttpLoggingInterceptor\nBODY en debug]
    LI --> Net[OkHttp / Red]
    Net --> LI
    LI --> Resp[Response]
```

- **AuthInterceptor** — agrega `Authorization: Bearer {token}` si `SecureStorage.accessToken != null`. Antes del login, `accessToken` es `null` → no inyecta token.
- **RetryInterceptor** — backoff exponencial para timeouts y 5xx. No reintenta 4xx.
- **UnauthorizedInterceptor** — en 401, emite a `SessionEvents` (SharedFlow). `AppViewModel` colecta y hace logout.
- **HttpLoggingInterceptor** — `Level.BODY` en debug, `Level.NONE` en release. Controlado con `BuildConfig.DEBUG`.

---

## Retry

| Parámetro | Valor |
|-----------|-------|
| maxRetries | 2 |
| initialDelay | 500ms |
| backoffMultiplier | 2x |
| maxDelay | 4000ms |

Reintenta: timeouts, conexión perdida, sin conexión, 5xx.
No reintenta: 4xx (errores del cliente).

---

## Respuestas API

Las respuestas del backend vienen envueltas en `BaseResponse<T>`:

```kotlin
data class BaseResponse<T>(
    val data: T,
    val success: Boolean,
    val message: String?
)
```

Los ApiServices devuelven `Response<BaseResponse<T>>`. El RepositoryImpl extrae `body()?.data` y maneja errores.

---

## SessionEvents — bus de 401

```kotlin
object SessionEvents {
    private val _unauthorized = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val unauthorized: SharedFlow<Unit> = _unauthorized.asSharedFlow()

    fun notifyUnauthorized() { _unauthorized.tryEmit(Unit) }
}
```

Equivalente al `NotificationCenter.post(.egxSessionExpired)` de iOS. El interceptor emite desde el hilo de OkHttp; `AppViewModel` colecta en `viewModelScope` (main thread).

---

## Entornos

| Build type | BASE_URL |
|------------|----------|
| Debug | `https://crt-smt-atlbqiwvnq-tl.a.run.app/` |
| Release | Mismo que debug (⚠️ pendiente cambiar a producción) |

Cambiar URL: editar `buildConfigField("String", "BASE_URL", "\"...\"")` en `app/build.gradle.kts`.

---

## Timeouts

| Tipo | Valor |
|------|-------|
| Connect | 20s |
| Read | 35s |
