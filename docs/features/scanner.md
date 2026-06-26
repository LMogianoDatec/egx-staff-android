# Feature: Scanner

Valida acceso de invitados mediante QR en dos pasos: verificar y confirmar.

## Endpoints

```
Paso 1 — Verificar:   GET  /api/v1/scanner/v2/check/{identityId}
Paso 2 — Confirmar:   POST /api/v1/scanner/scan
```

---

## Flujo de escaneo

```mermaid
flowchart TD
    A[ScannerScreen\nCameraX + ML Kit Barcode] --> B[QR detectado]
    B --> C[QRPayloadParser\nextrae identityId del token PASETO]
    C --> D[CheckAccessUseCase\nGET /scanner/v2/check/id]
    D --> E{AccessOutcome}
    E -->|Granted| F[Muestra info del invitado\nAttendee]
    F --> G[Usuario toca Confirmar]
    G --> H[ConfirmAttendanceUseCase\nPOST /scanner/scan]
    H --> I{ConfirmResult}
    I -->|Registered| J[Haptics.success\nestado verde]
    I -->|AlreadyScanned| K[Haptics.warning\nestado naranja]
    E -->|Denied| L[Haptics.error\nestado rojo]
```

---

## Estados del ViewModel

```mermaid
stateDiagram-v2
    state ScannerPhase {
        [*] --> Scanning
        Scanning --> Processing : QR detectado
        Processing --> ShowingResult : respuesta recibida
        ShowingResult --> Scanning : usuario descarta resultado
    }
    state ConfirmPhase {
        [*] --> Idle
        Idle --> Loading : toca Confirmar
        Loading --> Done : ConfirmResult recibido
        Done --> Idle : dismiss
    }
```

`ScannerViewModel` recibe `eventId` y `sessionId` como parámetros de construcción (Koin parametrized injection).

---

## QR Parsing

`QRPayloadParser` soporta dos formatos:
1. **Token PASETO** — extrae `identityId` del payload (base64url decode del segmento de claims → JSON → campo `idn`)
2. **String directo** — fallback para strings con prefijo `idn_*`

---

## Funcionalidades

- **CameraX** con `ImageAnalysis` + **ML Kit Barcode** para detección en tiempo real
- Control de linterna (flash torch on/off)
- `CameraPermissionView` — guía al usuario a Configuración si deniega permiso
- `ScannerUnsupportedView` — fallback para dispositivos sin cámara trasera
- Animación de frame QR durante escaneo activo (`QRTargetFrameView`)
- Haptic feedback: `success` / `warning` / `error` via `HapticManager`

---

## Archivos clave

| Archivo | Responsabilidad |
|---------|-----------------|
| `scanner/domain/model/AccessOutcome.kt` | `sealed class`: `Granted(attendee)` / `Denied(reason)` |
| `scanner/domain/model/ConfirmResult.kt` | `Registered` / `AlreadyScanned` |
| `scanner/domain/usecase/CheckAccessUseCase.kt` | Paso 1: verifica QR |
| `scanner/domain/usecase/ConfirmAttendanceUseCase.kt` | Paso 2: confirma asistencia |
| `scanner/domain/util/QRPayloadParser.kt` | Extrae identityId de PASETO o string directo |
| `scanner/presentation/ScannerViewModel.kt` | Máquina de estados del flujo de escaneo |
| `scanner/presentation/screen/ScannerScreen.kt` | UI con CameraX |
| `scanner/presentation/screen/components/ResultSheetView.kt` | Sheet con info del invitado + Confirmar |
