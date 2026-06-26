# 003: Rutas @Serializable tipadas (no string routes)

## Status: Accepted

## Decisión

Las rutas de Navigation Compose se definen como clases `@Serializable` tipadas en lugar de strings.

```kotlin
// Patrón adoptado:
object Route {
    @Serializable data object Events
    @Serializable data object Sessions
    @Serializable data class Scanner(val eventId: String, val sessionId: String)
}

// En NavHost:
composable<Route.Scanner> { backStackEntry ->
    val route = backStackEntry.toRoute<Route.Scanner>()
    ScannerScreen(eventId = route.eventId, sessionId = route.sessionId)
}

// Navegar:
navController.navigate(Route.Scanner(eventId = "123", sessionId = "456"))

// Patrón descartado:
navController.navigate("scanner/{eventId}/{sessionId}")
navController.navigate("scanner/$eventId/$sessionId")
```

## Contexto

Navigation Compose originalmente usaba strings de ruta (`"scanner/{eventId}"`) que requerían:
- Extraer parámetros con `backStackEntry.arguments?.getString("eventId")` — frágil y sin tipos.
- Definir argumentos con `navArgument("eventId") { type = NavType.StringType }` — verboso.
- Un typo en el string no da error en compilación.

Navigation Compose 2.8+ soporta rutas `@Serializable` con `toRoute<T>()` — el compilador valida que los parámetros sean correctos y los argumentos se deserializan automáticamente.

**Decisión paralela a iOS:** iOS usa `enum Route: Hashable` con `[Route]` como stack. Android usa `@Serializable` con `NavHost`. Misma intención (tipos en compile time), diferentes mecanismos (el stack tipado de iOS no es compatible con el NavBackStack de Compose).

## Consecuencias

- **Positivo**: Errores de parámetros faltantes o de tipo incorrecto → error en compilación.
- **Positivo**: Sin parsing manual de strings para extraer argumentos.
- **Positivo**: Refactoring de rutas es seguro — el compilador señala todos los call sites.
- **Negativo**: Requiere `@Serializable` y el plugin de Kotlin Serialization.
- **Negativo**: `@Serializable data object` es más verboso que un string.
- **Límite**: Para deep links externos (URLs del SO) se necesita mapear strings a tipos de todas formas — evaluar cuando el proyecto lo requiera.
