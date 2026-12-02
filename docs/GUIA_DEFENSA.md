# Guía para la defensa individual (EP5 · 15 min · sin IA)

El **40% de la nota** es la modificación en vivo (paso 9). Practiquen estas modificaciones hasta hacerlas sin mirar.

## Recorrido de un gasto (para explicar la arquitectura)
`Formulario.kt` → `GastosViewModel.guardar()` (valida con `Validador`) → `GastoRepository.crear()` → `GastosApi` (Retrofit, `POST api/gastos`)
→ `GastoController.crear()` (gastos-service) → `UsuarioClient.existe()` (pregunta a usuarios-service) → `GastoRepository` JPA → base H2.
Luego `listar()` vuelve a pedir la lista y `Lista.kt` la muestra.

## Modificación 1: agregar un campo nuevo al gasto (ej. `nota`)
1. `backend/gastos-service/.../Gasto.java`: `private String nota;` + getter/setter.
2. `GastoController.actualizar`: `existente.setNota(datos.getNota());`
3. Reiniciar gastos-service (`ddl-auto=update` crea la columna sola).
4. App `data/Modelos.kt`: `val nota: String = ""` en `Gasto`.
5. `GastosViewModel`: `var nota by mutableStateOf("")`; incluirla en `nuevo()`, `editar()` y en el `Gasto(...)` de `guardar()`.
6. `Formulario.kt`: un `Campo(vm.nota, { vm.nota = it }, "Nota", Icons.Default.Edit, null)`.
7. `Lista.kt` (GastoCard): mostrar `g.nota`.
8. Test: agregar un caso en `GastosViewModelTest`.

## Modificación 2: endpoint nuevo (ej. total gastado de un usuario)
1. `GastoRepository.java`: `@Query("select coalesce(sum(g.monto),0) from Gasto g where g.usuarioEmail = :email") Double total(@Param("email") String email);`
2. `GastoController.java`: `@GetMapping("/total") public Double total(@RequestParam String usuarioEmail) { return repo.total(usuarioEmail); }`
3. App `RetrofitService.kt` (GastosApi): `@GET("api/gastos/total") suspend fun total(@Query("usuarioEmail") email: String): Double`
4. `Repositorios.kt` → ViewModel → pantalla.

## Modificación 3: nueva validación
`Validador.kt` (ej. monto máximo 10.000.000) + mensaje + caso en `ValidadorTest`.

## Modificación 4: corregir un error
URL o puerto equivocado (`ApiConfig` / `application.properties`), un `@PUT` mal escrito, un campo con distinto nombre entre la app y el servidor.
Aprendan a leer el Logcat (filtro `OkHttp`) y la consola de Spring.

## Preguntas probables
- **¿Por qué MVVM?** Separa UI, estado y datos; el ViewModel sobrevive a rotaciones; permite probar la lógica sin pantalla.
- **¿Qué hace `RetrofitService` y por qué 3 baseUrl?** Construye los clientes: 2 microservicios propios (http local) y 1 API externa (https).
- **¿Diferencia entre API externa y microservicio?** El microservicio es nuestro (decidimos modelo, endpoints y BD); la API externa es de un tercero y solo la consumimos. Si la externa falla, la app sigue funcionando (`DolarViewModel` captura el error).
- **¿Qué es `10.0.2.2`?** El `localhost` del PC visto desde el emulador.
- **¿Por qué `usesCleartextTraffic`?** Los microservicios locales usan http y Android bloquea http por defecto.
- **¿Cómo se protege la contraseña?** El servidor la guarda con BCrypt (hash con sal); la app nunca la almacena.
- **¿Por qué gastos-service llama a usuarios-service?** Para validar que el usuario exista: comunicación entre microservicios.
- **¿Qué se mockea en las pruebas y por qué?** Los repositorios/APIs: para no depender de la red y probar solo la lógica del ViewModel.
- **¿Qué hace `MainDispatcherRule`?** Reemplaza `Dispatchers.Main`, que no existe en pruebas JVM, para poder probar `viewModelScope`.
- **¿Cómo se firma el APK?** `keytool` crea el .jks → `keystore.properties` → `signingConfigs` en `app/build.gradle.kts` → `assembleRelease`.
- **¿Por qué se quitó Room?** La persistencia ahora es remota (microservicio); Room guardaba solo en el teléfono.
