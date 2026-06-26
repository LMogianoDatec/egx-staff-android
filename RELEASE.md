# Release

```bash
./release.sh
```

Outputs en `app/build/outputs/bundle/release/`:
- `app-release.aab` → Play Console
- `native-debug-symbols.zip` → "Símbolos de depuración nativa"

## Antes de correr
- `NetworkConfig.kt` BASE_URL = producción
- `versionCode` incrementado en `app/build.gradle.kts`
- `key.properties` existe en raíz
