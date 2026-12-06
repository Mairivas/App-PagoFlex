# PagoFlex - App Android

Aplicación móvil de PagoFlex (DSY1105, Evaluación Sumativa 3, DUOC UC): permite a las personas ver y pagar sus compromisos de pago de distintas empresas, a los agentes gestionar reportes de problemas y a los ejecutivos de empresa administrar los compromisos de su empresa.

## Integrantes

- Maicol Rivas (GitHub: Mairivas)
Trabajo individual: todos los commits corresponden al único integrante, con autorización del profesor.

Repositorio de los microservicios: https://github.com/Mairivas/Microservicios-PagoFlex

## Tecnologías

Kotlin, Jetpack Compose (Material 3), MVVM, Coroutines y Flow, Navigation Compose, Retrofit + OkHttp + Gson, DataStore (solo el token de sesión), WorkManager (avisos de vencimiento). Sin Room ni SQLite: todos los datos viven en MySQL detrás de los microservicios.

- Android Studio, AGP 9.4, Kotlin 2.1, compileSdk 37, targetSdk 36, minSdk 26.
- La app habla solo con el API Gateway (`http://10.0.2.2:8080/` en el emulador, configurado en `BuildConfig.BASE_URL`).

## Funcionalidades

Acceso: splash, login, registro de usuario final (RUT con dígito verificador, comuna desde la API), recuperación de clave con un código enviado por correo, cierre de sesión y perfil (foto desde cámara o galería, editar nombres y apellidos, cambiar clave).

Usuario final
- Inicio: total por pagar del mes, próximo vencimiento, compromisos vencidos, hora de actualización, indicador de cumplimiento con su categoría y tarjeta de UF y dólar (mindicador.cl, tiempo de espera de 5 s, si falla muestra "no disponibles" sin bloquear nada).
- Compromisos de todas las empresas, filtros por estado, detalle con folio, monto, recargo, días de atraso y total, reporte asociado. El detalle y la pantalla de pago muestran también el total en UF del día (mindicador.cl).
- Pago con confirmación y opción de cancelar; medio de pago opcional (pago directo, tarjeta o transferencia con validación visual de los datos, que no se guardan). Comprobante con número único y RUT parcialmente oculto.
- Historial de pagos con filtros por empresa y período.
- Reportar un problema con un compromiso (motivos de la lista, comentario, foto desde cámara o galería) y ver el estado y la respuesta en Mis reportes.
- Avisos de vencimiento: 1, 3 o 5 días de anticipación o desactivados, notificación local con WorkManager (sin avisos entre 22:00 y 08:00).

Agente PagoFlex
- Bandeja de reportes con filtro por estado, paginación y marca de atrasado (más de 2 días hábiles abierto), tomar un reporte y resolverlo con respuesta obligatoria. El detalle muestra la foto adjunta por el usuario.
- Crear cuentas de cliente o de ejecutivo, eligiendo la empresa del ejecutivo. El registro público solo crea clientes.

Ejecutivo de empresa
- Compromisos de su empresa con filtros por estado y mes, detalle, anulación con motivo, registro de compromisos por RUT y resumen de cobranza del mes. En un compromiso en revisión ve el reporte del usuario con su foto (solo lectura).

## Endpoints que consume

Todos pasan por el API Gateway (puerto 8080).

| Método | Ruta | Servicio |
|---|---|---|
| POST | `/api/auth/login`, `/api/auth/registro` | auth-service |
| POST | `/api/auth/recuperar-clave/solicitud`, `/api/auth/recuperar-clave/confirmacion` | auth-service |
| GET | `/api/comunas` | auth-service |
| GET, PUT | `/api/usuarios/perfil` | auth-service |
| POST | `/api/usuarios/cambiar-clave`, `/api/usuarios/cuentas` | auth-service |
| GET | `/api/compromisos`, `/api/compromisos/resumen`, `/api/compromisos/cobranza`, `/api/compromisos/empresas`, `/api/compromisos/{id}` | compromisos-service |
| POST | `/api/compromisos`, `/api/compromisos/{id}/anular` | compromisos-service |
| POST, GET | `/api/pagos`, `/api/pagos`, `/api/pagos/{id}`, `/api/pagos/cumplimiento` | pagos-service |
| POST, GET | `/api/reportes` | soporte-service |
| PUT | `/api/reportes/{id}/tomar`, `/api/reportes/{id}/resolver` | soporte-service |
| GET | `/api/reportes/compromiso/{id}` | soporte-service |
| PUT, GET | `/api/reportes/{id}/evidencia` | soporte-service |

API externa: `GET https://mindicador.cl/api` (UF y dólar del día), llamada directa desde la app.

## Cómo ejecutar

1. Levantar MySQL (Laragon) y los microservicios siguiendo el README del repositorio Microservicios.
2. Abrir la carpeta `App` en Android Studio, esperar la sincronización de Gradle y ejecutar en un emulador (Pixel con API 36 o 37). El emulador llega al PC con `10.0.2.2`.
3. Para un teléfono físico: cambiar `BASE_URL` en `app/build.gradle.kts` por la IP del PC en la red local y agregarla a `res/xml/network_security_config.xml`.
4. Pruebas unitarias: `gradlew testDebugUnitTest`. Compilar: `gradlew assembleDebug`.
5. Release firmado: `gradlew assembleRelease bundleRelease` (usa `pagoflex-release.jks`, que se entrega aparte).

## Usuarios de prueba

Clave de todos: `PagoFlex2026!`

| Rol | Correo |
|---|---|
| Usuario final | `crojas@correo.ejemplo`, `lmunoz@correo.ejemplo` |
| Agente PagoFlex | `alagos@pagoflex.ejemplo` |
| Ejecutivo (Altos del Maipo) | `psaavedra@altosmaipo.ejemplo` |
| Ejecutivo (Club Los Halcones) | `gcarrasco@loshalcones.ejemplo` |
| Ejecutivo (Plaza Oriente) | `mleiva@plazaoriente.ejemplo` |
| Ejecutivo (Crédito Andino) | `chenriquez@creditoandino.ejemplo` |

Cada ejecutivo solo ve los compromisos de su empresa; los compromisos de Camila Rojas pertenecen a Plaza Oriente, Club Los Halcones, Crédito Andino y Manos Abiertas.

## APK firmado y .jks

- APK firmado: [`release/app-release.apk`](release/app-release.apk) en este repositorio. Apunta a `http://10.0.2.2:8080/`, por lo que se prueba en un emulador en el mismo PC de los microservicios; para un teléfono físico ver el paso 3 de Cómo ejecutar.
- El archivo `pagoflex-release.jks` (alias `pagoflex`) se ubica en la raíz del proyecto `App`. Se entrega en el ZIP de entregables junto al `.apk` y el `.aab`, y no se publica en GitHub por seguridad.

Certificado generado con `keytool` (almacén `pagoflex-release.jks`, alias `pagoflex`, RSA 2048, validez 10.000 días):

```
Propietario: CN=PagoFlex, OU=DSY1105, O=DUOC UC, L=Santiago, C=CL
Huella SHA-256: 88:74:01:B2:4B:C2:2C:53:A2:FB:8C:36:2B:B9:55:69:F4:C9:E5:1A:A8:F3:85:49:B8:1D:EB:76:B3:B4:15:46
```

Generación: `./gradlew assembleRelease bundleRelease` con `signingConfigs.release` en `app/build.gradle.kts`. La firma del `.aab` (META-INF/PAGOFLEX.RSA) y la del `.apk` (esquema v2) usan esta misma huella.

Verificación del APK: `apksigner verify --verbose --print-certs app-release.apk`.

