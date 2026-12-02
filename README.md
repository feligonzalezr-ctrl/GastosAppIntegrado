# Mis Gastos – Aplicación móvil de control de gastos personales

Aplicación móvil desarrollada para el ramo **DSY1105 – Desarrollo de Aplicaciones Móviles**, de Duoc UC. Su objetivo es permitir a los usuarios registrar, administrar y consultar sus gastos personales desde una aplicación Android.

El proyecto contempla una primera etapa (EP2), con funcionalidades locales, y una segunda etapa (EP4), que incorpora microservicios, consumo de una API externa, pruebas unitarias y generación de APK firmado.

## Información del proyecto

- **Institución:** Duoc UC
- **Asignatura:** DSY1105 – Desarrollo de Aplicaciones Móviles
- **Equipo:** N.º 17
- **Integrantes:**
  - Felipe González –
- **Repositorio:** https://github.com/feligonzalezr-ctrl/GastosAppIntegrado

Usuarios-service:
http://localhost:8081/api/usuarios/ping

Gastos-service:
http://localhost:8082/api/gastos/ping

Mostrar las bases de datos

Abre las consolas H2:
- Usuarios: http://localhost:8081/h2-console

- Gastos: http://localhost:8082/h2-console

Comprueba las conexiones con sus respectivas URL JDBC:

jdbc:h2:file:./data/usuariosdb

jdbc:h2:file:./data/gastosdb


Usuario sa, contraseña vacía.

## Funcionalidades principales

- Registro e inicio de sesión de usuarios.
- Almacenamiento y validación de contraseñas mediante BCrypt.
- Creación, consulta, edición y eliminación de gastos personales.
- Registro de fotografías como comprobantes de gastos mediante la cámara.
- Obtención de ubicación mediante GPS.
- Consulta del valor del dólar mediante la API externa de mindicador.cl.
- Indicadores de carga, animaciones y manejo de errores de conexión.
- Comunicación entre la aplicación Android y los microservicios mediante Retrofit.

## Tecnologías utilizadas

### Aplicación móvil

- Kotlin.
- Android Studio.
- Jetpack Compose.
- Arquitectura MVVM.
- Retrofit.
- Coroutines.

### Backend

- Java 17.
- Spring Boot 3.3.
- Spring Data JPA.
- H2 Database.
- BCrypt.
- Maven.

### Pruebas y herramientas

- JUnit 4.
- MockK.
- kotlinx-coroutines-test.
- Git y GitHub.
- Trello.

## Arquitectura del sistema

El proyecto utiliza una arquitectura basada en una aplicación Android que se comunica con dos microservicios independientes.

```text
                  APLICACIÓN ANDROID
                         |
                    Retrofit
                         |
              +----------+----------+
              |                     |
              v                     v
       usuarios-service      gastos-service
          Puerto 8081           Puerto 8082
              |                     |
              v                     v
         Base de datos         Base
