# Mis Gastos – App móvil de control de gastos personales

Proyecto de **DSY1105 Desarrollo de Aplicaciones Móviles (DuocUC)** – Evaluación Parcial 2 (app local) y **Evaluación Parcial 4** (integración con microservicios, API externa, pruebas y APK firmado).

## 1. Nombre del proyecto
**Mis Gastos** (GastosApp) – Equipo N° 17

## 2. Integrantes
| Nombre | Rol principal |
|---|---|
| Felipe González | _completar_ |
| _Compañero/a_ | _completar_ |

Repositorio: https://github.com/feligonzalezr-ctrl/GastosApp.git

## 3. Funcionalidades
- Registro e inicio de sesión (validación visual por campo). **Las cuentas viven en el microservicio `usuarios-service`**; la contraseña se guarda cifrada con BCrypt.
- CRUD de gastos (crear, listar, editar, eliminar) con total acumulado. **Los gastos se guardan en el microservicio `gastos-service`** (persistencia remota); cada usuario ve solo los suyos.
- Cámara (foto del comprobante) y ubicación GPS del gasto, con permisos en tiempo de ejecución.
- **API externa:** el valor del dólar (mindicador.cl) se muestra junto al total, que además se expresa en USD.
- Animaciones: transiciones, mensajes de error, botón con escala, total animado, tarjetas que se expanden.
- Estados de carga y errores de conexión con botón "Reintentar".

## Arquitectura
```
App Android (Kotlin + Compose, MVVM)               Microservicios (Spring Boot + H2)
 ├─ data/Modelos.kt          data classes           ├─ usuarios-service  :8081  (registro, login, BCrypt)
 ├─ data/remote/             Retrofit               └─ gastos-service    :8082  (CRUD gastos; consulta a
 │   RetrofitService.kt        (UsuariosApi,                                      usuarios-service para validar)
 │                              GastosApi,
 │                              IndicadoresApi)     API externa
 ├─ data/Repositorios.kt     repositorios            └─ https://mindicador.cl/api/dolar
 ├─ viewmodel/               Auth, Gastos, Dolar + FabricaVM
 ├─ ui/                      pantallas Compose (Auth, Lista, Formulario, Componentes)
 └─ util/                    Validador, Conversor, Recursos (cámara y GPS)
```

## 4. Endpoints utilizados

### Microservicio `usuarios-service` (http://localhost:8081)
| Método | Ruta | Respuestas |
|---|---|---|
| POST | `/api/usuarios/registro` (`nombre`, `email`, `clave`) | 201 creado · 409 correo repetido · 400 datos inválidos |
| POST | `/api/usuarios/login` (`email`, `clave`) | 200 ok · 401 credenciales incorrectas |
| GET | `/api/usuarios/{email}` | 200 · 404 (lo usa `gastos-service`) |

### Microservicio `gastos-service` (http://localhost:8082)
| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/gastos?usuarioEmail=` | Gastos del usuario (nuevo primero) |
| GET | `/api/gastos/{id}` | Un gasto |
| POST | `/api/gastos` | Crea (`titulo`, `monto`, `categoria`, `fecha`, `fotoUri`, `lat`, `lng`, `usuarioEmail`) |
| PUT | `/api/gastos/{id}` | Actualiza (403 si el gasto es de otro usuario) |
| DELETE | `/api/gastos/{id}` | Elimina |

Consola de la base de datos: `http://localhost:8081/h2-console` y `http://localhost:8082/h2-console`
(JDBC URL `jdbc:h2:file:./data/usuariosdb` y `jdbc:h2:file:./data/gastosdb`, usuario `sa`, sin contraseña).

### API externa
| Método | URL | Uso |
|---|---|---|
| GET | `https://mindicador.cl/api/dolar` | Valor del dólar para mostrar el total en USD |

## 5. Pasos para ejecutar
**Requisitos:** JDK 17+, Android Studio (Koala o superior), Maven (o IntelliJ / Spring Tools), emulador o celular.

1. **Microservicios** (primero `usuarios-service`, luego `gastos-service`). No hace falta instalar Maven: cada servicio trae `mvnw`.
   - Windows: doble clic en `backend/iniciar-servicios.bat` (abre dos ventanas), o a mano:
     ```
     cd backend\usuarios-service
     .\mvnw.cmd spring-boot:run        (puerto 8081)
     cd backend\gastos-service
     .\mvnw.cmd spring-boot:run        (puerto 8082)
     ```
   - Linux/Mac (con Maven instalado): `backend/iniciar-servicios.sh`.
   - La primera vez descarga Maven y las librerías (varios minutos). Debe terminar mostrando `Started UsuariosServiceApplication`.
   - Si `mvnw.cmd` no logra descargar Maven, instálalo con `winget install Apache.Maven` (cierra y abre la terminal) y usa `mvn spring-boot:run`.
2. **App:** abrir la carpeta del proyecto en Android Studio, esperar el Gradle Sync y ejecutar (▶) en un emulador.
   - El emulador llega al PC con `10.0.2.2` (configurado en `data/remote/RetrofitService.kt`, objeto `ApiConfig`).
   - Con celular físico: cambiar esas URLs por la IP del PC en la WiFi (y el celular en la misma red).
   - Para cámara y GPS en el emulador, configurarlos en *Extended controls*.
3. Registrar un usuario y comenzar a agregar gastos.
4. **Pruebas unitarias:** `./gradlew test` (o clic derecho en `app/src/test` → *Run Tests with Coverage*).

### Si la app dice "error del servidor"
1. Comprueba Java: `java -version` debe decir 17 o más (Maven no hace falta: se usa `mvnw`).
2. Levanta los servicios (`backend/iniciar-servicios.bat` en Windows, o `.sh`) y espera a ver `Started UsuariosServiceApplication` y `Started GastosServiceApplication`.
3. En el navegador del PC abre `http://localhost:8081/api/usuarios/ping` y `http://localhost:8082/api/gastos/ping`: ambos deben mostrar `{"estado":"ok"}`.
4. En la app, pantalla de login, toca **"Probar conexión con el servidor"**: muestra si el emulador llega al servicio y, si no, el motivo exacto.
5. Si el puerto está ocupado, cambia `server.port` en `application.properties` y la URL en `ApiConfig` (`data/remote/RetrofitService.kt`).

### Generar el APK firmado
```bash
# 1) Crear la llave (.jks) una sola vez
keytool -genkeypair -v -keystore keystore/gastos.jks -alias gastos -keyalg RSA -keysize 2048 -validity 10000
# 2) Copiar keystore.properties.example -> keystore.properties y poner tus contraseñas
# 3) Compilar el release firmado
./gradlew assembleRelease
# Resultado: app/build/outputs/apk/release/app-release.apk  (copiarlo a la carpeta entrega/)
```
Alternativa gráfica: *Build → Generate Signed App Bundle / APK → APK*.

## 6. Captura del APK firmado y .jks
_Agregar las capturas en `docs/capturas/`:_
- `![APK firmado](docs/capturas/apk.png)`
- `![Llave jks](docs/capturas/jks.png)`

## Pruebas unitarias
JUnit 4 + MockK + kotlinx-coroutines-test sobre `Validador`, `Conversor`, los tres repositorios y los tres ViewModels
(la red se simula con mocks, no se usa internet).

## Tecnologías
Kotlin · Jetpack Compose · Material 3 · Navigation Compose · Retrofit + OkHttp + Gson · Coil · Google Play Services Location ·
Spring Boot 3.3 · Spring Data JPA · H2 · BCrypt · JUnit · MockK · GitHub · Trello
