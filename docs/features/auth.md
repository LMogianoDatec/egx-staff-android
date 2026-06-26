# Feature: Auth

Gestiona login, almacenamiento seguro de sesión y detección de expiración.

## Endpoint

```
POST /api/v1/mobile
Body:     { device_name, password }
Response: { token, email, id, duration }
```

---

## Flujo de login

```mermaid
sequenceDiagram
    participant LS as LoginScreen
    participant VM as LoginViewModel
    participant UC as LoginUseCase
    participant Repo as AuthRepositoryImpl
    participant Remote as AuthRemoteDataSource
    participant Local as AuthLocalDataSource
    participant App as AppViewModel

    LS->>VM: handle(LoginIntent.Submit)
    VM->>UC: invoke(credentials)
    UC->>Repo: login(credentials)
    Repo->>Remote: login(dto) → Retrofit → Backend
    Remote-->>Repo: LoginResponseDTO
    Repo->>Local: save(session) → SecureStorage
    Repo-->>UC: AuthSession
    UC-->>VM: AuthSession
    VM->>App: didAuthenticate(session)
    App-->>LS: AuthState → Authenticated → EventsScreen
```

---

## Expiración de sesión

```mermaid
stateDiagram-v2
    [*] --> Launching
    Launching --> Unauthenticated : tokenExpiresAt <= now
    Launching --> Authenticated : sesión válida
    Authenticated --> Unauthenticated : logout explícito
    Authenticated --> Unauthenticated : ON_RESUME → tokenExpiresAt <= now
    Authenticated --> Unauthenticated : 401 → UnauthorizedInterceptor → SessionEvents
```

1. **Al abrir la app** — `LoadSessionUseCase` compara `tokenExpiresAt` con `System.currentTimeMillis()`. Si expiró, limpia `SecureStorage` → `AuthState.Unauthenticated`.
2. **Al volver al frente** — `AppRootView` tiene `LifecycleEventObserver`. En `ON_RESUME` llama `appViewModel.revalidateSession()`.
3. **En 401 del backend** — `UnauthorizedInterceptor` llama `SessionEvents.notifyUnauthorized()`. `AppViewModel` colecta el `SharedFlow` en `viewModelScope` y hace logout.

---

## Almacenamiento (SecureStorage)

`EncryptedSharedPreferences` con AES256-GCM via Android Keystore.

| Clave | Tipo | Contenido |
|-------|------|-----------|
| `access_token` | String | JWT / Bearer token |
| `refresh_token` | String | Token de refresco |
| `user_id` | String | ID del operador |
| `user_profile` | String (JSON) | email, full_name, role |
| `expires_at` | Long | Unix timestamp en ms |

Solo `AuthLocalDataSource` accede a `SecureStorage`. Ninguna otra capa toca el storage directamente.

---

## Archivos clave

| Archivo | Responsabilidad |
|---------|-----------------|
| `auth/domain/model/AuthSession.kt` | Entidad de sesión |
| `auth/domain/usecase/LoginUseCase.kt` | Orquesta login |
| `auth/domain/usecase/LoadSessionUseCase.kt` | Valida sesión al launch |
| `auth/domain/usecase/LogoutUseCase.kt` | Limpia SecureStorage y estado |
| `auth/data/repository/AuthRepositoryImpl.kt` | Implementación concreta |
| `auth/data/datasource/AuthLocalDataSource.kt` | Wrapper de SecureStorage |
| `auth/data/datasource/AuthRemoteDataSource.kt` | Llamada al backend |
| `auth/presentation/LoginViewModel.kt` | Estado y lógica de presentación |
