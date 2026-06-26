# 002: Uso de dependencias externas (Koin, Retrofit, Moshi, etc.)

## Status: Accepted

## Decisión

El proyecto usa dependencias externas bien establecidas para capacidades que Android no provee idiomáticamente de forma nativa.

**Dependencias adoptadas:**

| Librería | Reemplaza a | Por qué |
|----------|-------------|---------|
| **Koin** | Manual DI / Hilt | Declarativo, sin anotaciones, fácil de leer |
| **Retrofit + OkHttp** | HttpURLConnection / Ktor | Estándar de facto Android, interceptores de primera clase |
| **Moshi** | Gson / kotlinx.serialization | Kotlin-first, null-safe, rápido |
| **CameraX + ML Kit** | Camera2 API | API de alto nivel, mantenida por Google |
| **Coil** | Picasso / Glide | Kotlin-first, Compose-native, coroutines |
| **EncryptedSharedPreferences** | Manual AES | Parte de AndroidX Security — AES-256-GCM via Android Keystore |

## Contexto

A diferencia del proyecto iOS (que adoptó cero dependencias externas), Android tiene menos alternativas nativas para capacidades como DI, networking, y JSON. Las opciones nativas (Hilt, Ktor, kotlinx.serialization) existen pero tienen trade-offs específicos:

- **Hilt** requiere anotaciones en Application, Activities, y cada punto de inyección — más acoplamiento al framework.
- **Ktor** es más verboso que Retrofit para una API REST simple.
- **kotlinx.serialization** requiere el plugin de compilación de Kotlin Serialization — Moshi es suficiente para este dominio.

El criterio de selección fue: **librería estable + equipo pequeño + proyecto de dominio acotado**. Librerías maduras con APIs estables reducen el riesgo de breaking changes.

## Consecuencias

- **Positivo**: Menos código propio a mantener para networking y DI.
- **Positivo**: Interceptores de OkHttp son más maduros y extensibles que un wrapper manual de URLSession.
- **Positivo**: CameraX abstrae la complejidad de Camera2 API y el ciclo de vida de la cámara.
- **Negativo**: Dependencia de terceros — breaking changes potenciales entre versiones mayores.
- **Negativo**: Mayor tiempo de sync de Gradle y tamaño del APK (mitigado con R8 minification en Release).
- **Límite**: Evitar librerías de UI opinionadas (Redux, MVI frameworks) — el patrón MVVM-I propio es suficiente.
