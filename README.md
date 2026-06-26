# EGX Staff — Android

Control de acceso QR para personal autorizado en eventos EGX. Proyecto paralelo al cliente iOS — misma arquitectura, mismos endpoints, misma lógica de negocio.

---

## Requisitos

| Herramienta | Versión mínima |
|-------------|----------------|
| Android Studio | Meerkat 2024.3+ |
| compileSdk | 37 |
| minSdk | 26 (Android 8.0) |
| Kotlin | 2.0+ |
| JVM target | 11 |

---

## Quickstart

```bash
git clone <repo-url>
# Abrir en Android Studio → Gradle sincroniza automáticamente → Run
./gradlew installDebug    # alternativa por CLI
```

Para apuntar a otro servidor, editar `buildConfigField("BASE_URL", ...)` en `app/build.gradle.kts`.

### Signing (Release)

Crear `key.properties` en la raíz (no va al repo):

```properties
keyAlias=tu_alias
keyPassword=tu_contraseña
storeFile=/ruta/absoluta/keystore.jks
storePassword=contraseña_del_store
```

---

## Estructura

```
app/src/main/java/com/datec/egx/staff/
├── EGXStaffApp.kt         # Application — arranca Koin
├── MainActivity.kt        # Single Activity
├── app/                   # AuthState, AppViewModel, AppRootView
├── core/
│   ├── di/                # AppModule (grafo Koin completo)
│   ├── networking/        # ApiClient, interceptores, Failure, SessionEvents
│   ├── navigation/        # AppRouter, AppNavGraph, Route
│   ├── storage/           # SecureStorage (EncryptedSharedPreferences)
│   └── ui/                # Componentes LiquidGlass, theme, HapticManager
└── feature/
    ├── auth/              # Login, sesión, logout
    ├── events/            # Lista de eventos y sesiones
    └── scanner/           # Cámara, QR, validación y confirmación
```

Cada feature: `data/` · `domain/` · `presentation/`

---

## Documentación

| Documento | Contenido |
|-----------|-----------|
| [Arquitectura](docs/architecture.md) | Capas, ViewModel pattern, DI, navegación |
| [Networking](docs/networking.md) | ApiClient, interceptores, retry, logging |
| [Feature: Auth](docs/features/auth.md) | Login, almacenamiento de sesión, expiración |
| [Feature: Events](docs/features/events.md) | Lista de eventos, sesiones, selectedEvent |
| [Feature: Scanner](docs/features/scanner.md) | Flujo QR, estados, PASETO, confirmación |
| [Cómo agregar un feature](CONTRIBUTING.md) | Estructura, pasos, checklist |
| [Decisiones de arquitectura](docs/adr/) | ADRs — el por qué detrás de cada decisión |

---

## Estado

| Feature | Estado |
|---------|--------|
| Login con device_name + password | ✅ |
| Storage seguro (EncryptedSharedPreferences) | ✅ |
| Detección de sesión expirada (launch + resume + 401) | ✅ |
| Lista de eventos con búsqueda y pull-to-refresh | ✅ |
| Escaneo QR con CameraX + ML Kit | ✅ |
| Validación de acceso (check + confirm) | ✅ |
| Soporte PASETO tokens | ✅ |
| Build de Release con signing | ✅ |

## Deuda técnica

| Ítem | Prioridad |
|------|-----------|
| Release BASE_URL → producción real | Alta |
| Token refresh (actualmente dura ~1 semana) | Media |
| Internacionalización | Baja |

---

## Autores

**EGX Mobile Team**

- Leonardo Mogiano
- Elian Rene Huanca
