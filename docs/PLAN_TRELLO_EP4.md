# Plan EP4 – Trello y GitHub (Equipo 17)

> Los commits y tarjetas deben reflejar trabajo REAL de cada integrante: la pauta (IE 3.3.2) y la defensa piden mostrar *tus* commits y *tu* rol.
> Repártanse las tareas, háganlas ustedes en su máquina y revisen el código del otro antes de unir las ramas.

## Tarjetas (Por hacer · En progreso · En revisión · Hecho)
| Tarjeta | Responsable sugerido |
|---|---|
| Diseñar el modelo de datos remoto (Usuario, Gasto) | Ambos |
| usuarios-service: entidad, registro, login con BCrypt | Integrante 1 |
| gastos-service: entidad, CRUD, validación de usuario | Integrante 1 |
| Retrofit: RetrofitService + interfaces + repositorios | Integrante 2 |
| Migrar AuthViewModel y GastosViewModel a repositorios | Integrante 2 |
| Pantallas: estados de carga/error y botón Reintentar | Integrante 2 |
| API externa del dólar + tarjeta de total en USD | Integrante 1 |
| Pruebas unitarias: Validador, Conversor, repositorios | Integrante 1 |
| Pruebas unitarias: ViewModels | Integrante 2 |
| Generar .jks y APK firmado | Ambos (uno ejecuta, el otro documenta) |
| README y capturas | Ambos |
| Revisión cruzada (cada uno explica al otro lo que no hizo) | Ambos |

## Commits sugeridos (prefijos feat / fix / test / docs / chore)
- feat(backend): crear usuarios-service con registro y login (BCrypt)
- feat(backend): crear gastos-service con CRUD y validación de usuario
- feat(app): agregar Retrofit y RetrofitService con 3 clientes
- feat(app): crear repositorios y fabrica de ViewModels
- refactor(app): migrar Auth y Gastos de Room a microservicios
- feat(app): consumir API externa del dólar y mostrar total en USD
- feat(ui): agregar estados de carga y errores de conexión
- test: pruebas de Validador, Conversor y repositorios
- test: pruebas de AuthViewModel, GastosViewModel y DolarViewModel
- chore: configurar firma del APK (build.gradle.kts) y agregar jks
- docs: actualizar README para EP4

## Ramas
`main` (estable) · `develop` · `feature/backend-usuarios` · `feature/backend-gastos` · `feature/retrofit` · `feature/api-externa` · `feature/tests`.
Pull Request de cada feature a `develop`, revisado por el otro integrante.

## Entrega
1. Repositorio GitHub público + dar acceso al docente.
2. Subir el mismo código (zip) al enlace AVA grupal (un solo integrante).
3. Cada integrante activa su enlace AVA individual (nombre, apellido, N° de equipo, nombre de la app).
4. **No tocar el repositorio después de la fecha límite** (nota 1.0 automática).
