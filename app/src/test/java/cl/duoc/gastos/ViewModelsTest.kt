package cl.duoc.gastos

import cl.duoc.gastos.data.Gasto
import cl.duoc.gastos.data.GastoRepository
import cl.duoc.gastos.data.IndicadorRepository
import cl.duoc.gastos.data.ResultadoAuth
import cl.duoc.gastos.data.UsuarioRepository
import cl.duoc.gastos.viewmodel.AuthViewModel
import cl.duoc.gastos.viewmodel.DolarViewModel
import cl.duoc.gastos.viewmodel.GastosViewModel
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.just
import io.mockk.mockk
import io.mockk.slot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class AuthViewModelTest {
    @get:Rule val mainRule = MainDispatcherRule()

    // El repositorio se "mockea": no se usa red ni servidor real
    private val repo = mockk<UsuarioRepository>()
    private fun vm() = AuthViewModel(repo)

    @Test
    fun `registrar con datos invalidos no llama al servidor`() {
        val vm = vm()
        vm.nombre = "ab"; vm.email = "x"; vm.clave = "123"
        var exito = false
        vm.registrar { exito = true }
        assertFalse(exito)
        assertNotNull(vm.errNombre)
        assertNotNull(vm.errEmail)
        assertNotNull(vm.errClave)
        coVerify(exactly = 0) { repo.registrar(any(), any(), any()) }
    }

    @Test
    fun `registrar exitoso normaliza el correo y guarda el usuario`() {
        coEvery { repo.registrar("Felipe", "felipe@duoc.cl", "clave123") } returns
            ResultadoAuth.Exito("felipe@duoc.cl", "Felipe")
        val vm = vm()
        vm.nombre = " Felipe "; vm.email = " Felipe@Duoc.cl "; vm.clave = "clave123"
        var exito = false
        vm.registrar { exito = true }
        assertTrue(exito)
        assertEquals("felipe@duoc.cl", vm.usuario)
        assertFalse(vm.cargando)
    }

    @Test
    fun `registrar con correo repetido muestra el error`() {
        coEvery { repo.registrar(any(), any(), any()) } returns ResultadoAuth.CorreoDuplicado
        val vm = vm()
        vm.nombre = "Felipe"; vm.email = "f@duoc.cl"; vm.clave = "clave123"
        var exito = false
        vm.registrar { exito = true }
        assertFalse(exito)
        assertEquals("Ese correo ya está registrado", vm.error)
    }

    @Test
    fun `login correcto deja al usuario conectado`() {
        coEvery { repo.login("f@duoc.cl", "clave123") } returns ResultadoAuth.Exito("f@duoc.cl", "Felipe")
        val vm = vm()
        vm.email = "f@duoc.cl"; vm.clave = "clave123"
        var exito = false
        vm.login { exito = true }
        assertTrue(exito)
        assertEquals("f@duoc.cl", vm.usuario)
    }

    @Test
    fun `login con credenciales malas muestra el error`() {
        coEvery { repo.login(any(), any()) } returns ResultadoAuth.CredencialesInvalidas
        val vm = vm()
        vm.email = "f@duoc.cl"; vm.clave = "mala"
        vm.login { }
        assertEquals("Correo o contraseña incorrectos", vm.error)
        assertNull(vm.usuario)
    }

    @Test
    fun `login sin conexion muestra el mensaje del servidor`() {
        coEvery { repo.login(any(), any()) } returns ResultadoAuth.Falla("No se pudo conectar con el servidor")
        val vm = vm()
        vm.email = "f@duoc.cl"; vm.clave = "x"
        vm.login { }
        assertEquals("No se pudo conectar con el servidor", vm.error)
    }

    @Test
    fun `login sin clave no llama al servidor`() {
        val vm = vm()
        vm.email = "f@duoc.cl"; vm.clave = ""
        vm.login { }
        assertEquals("Ingresa tu contraseña", vm.errClaveLogin)
        coVerify(exactly = 0) { repo.login(any(), any()) }
    }

    @Test
    fun `probar conexion muestra el resultado del ping`() {
        coEvery { repo.ping() } returns "Servidor de usuarios OK"
        val vm = vm()
        vm.probarConexion()
        assertEquals("Servidor de usuarios OK", vm.info)
    }

    @Test
    fun `cerrar sesion limpia el usuario`() {
        val vm = vm()
        vm.usuario = "f@duoc.cl"
        vm.cerrarSesion()
        assertNull(vm.usuario)
    }
}

class GastosViewModelTest {
    @get:Rule val mainRule = MainDispatcherRule()

    private val repo = mockk<GastoRepository>()
    private val correo = "f@duoc.cl"
    private val gasto = Gasto(1, "Almuerzo", 5000.0, "Comida", 1700000000000, usuarioEmail = correo)

    private fun vm() = GastosViewModel(repo).also { it.setUsuario(correo) }

    private fun llenarFormulario(vm: GastosViewModel) {
        vm.titulo = "Almuerzo"; vm.monto = "5000,50"; vm.categoria = "Comida"
    }

    @Test
    fun `cargar sin usuario no llama al servidor`() {
        val vm = GastosViewModel(repo)
        vm.cargar()
        coVerify(exactly = 0) { repo.listar(any()) }
    }

    @Test
    fun `cargar llena la lista del usuario`() {
        coEvery { repo.listar(correo) } returns listOf(gasto, gasto.copy(id = 2, monto = 2500.0))
        val vm = vm()
        vm.cargar()
        assertEquals(2, vm.gastos.value.size)
        assertFalse(vm.cargando)
        assertNull(vm.error)
    }

    @Test
    fun `cargar muestra error si el servidor no responde`() {
        coEvery { repo.listar(correo) } throws RuntimeException("sin red")
        val vm = vm()
        vm.cargar()
        assertTrue(vm.error!!.contains("No se pudo conectar"))
        assertFalse(vm.cargando)
    }

    @Test
    fun `guardar con formulario invalido no llama al servidor`() {
        val vm = vm()
        var exito = false
        vm.guardar { exito = true }
        assertFalse(exito)
        assertNotNull(vm.errTitulo)
        assertNotNull(vm.errMonto)
        assertNotNull(vm.errCategoria)
        coVerify(exactly = 0) { repo.crear(any()) }
    }

    @Test
    fun `guardar gasto nuevo llama a crear con los datos del formulario`() {
        val enviado = slot<Gasto>()
        coEvery { repo.crear(capture(enviado)) } returns gasto
        coEvery { repo.listar(correo) } returns listOf(gasto)
        val vm = vm()
        vm.nuevo()
        llenarFormulario(vm)
        var exito = false
        vm.guardar { exito = true }
        assertTrue(exito)
        assertEquals(0L, enviado.captured.id)
        assertEquals(5000.5, enviado.captured.monto, 0.0001)   // la coma se convierte a punto
        assertEquals(correo, enviado.captured.usuarioEmail)
        assertEquals(1, vm.gastos.value.size)
        coVerify(exactly = 0) { repo.actualizar(any(), any()) }
    }

    @Test
    fun `guardar gasto editado llama a actualizar con su id`() {
        coEvery { repo.actualizar(1, any()) } returns gasto
        coEvery { repo.listar(correo) } returns listOf(gasto)
        val vm = vm()
        vm.editar(gasto)
        vm.titulo = "Almuerzo grande"
        var exito = false
        vm.guardar { exito = true }
        assertTrue(exito)
        coVerify(exactly = 1) { repo.actualizar(1, any()) }
        coVerify(exactly = 0) { repo.crear(any()) }
    }

    @Test
    fun `guardar muestra error y no avanza si el servidor falla`() {
        coEvery { repo.crear(any()) } throws RuntimeException("500")
        val vm = vm()
        llenarFormulario(vm)
        var exito = false
        vm.guardar { exito = true }
        assertFalse(exito)
        assertTrue(vm.error!!.contains("No se pudo guardar"))
        assertFalse(vm.cargando)
    }

    @Test
    fun `borrar elimina en el servidor y recarga`() {
        coEvery { repo.eliminar(1) } just Runs
        coEvery { repo.listar(correo) } returns emptyList()
        val vm = vm()
        vm.borrar(gasto)
        coVerify { repo.eliminar(1) }
        assertTrue(vm.gastos.value.isEmpty())
    }

    @Test
    fun `borrar muestra error si falla`() {
        coEvery { repo.eliminar(1) } throws RuntimeException("404")
        val vm = vm()
        vm.borrar(gasto)
        assertEquals("No se pudo eliminar el gasto.", vm.error)
    }

    @Test
    fun `nuevo limpia el formulario y editar lo llena`() {
        val vm = vm()
        vm.editar(gasto.copy(lat = -33.0, lng = -71.0))
        assertEquals(1L, vm.editandoId)
        assertEquals("Almuerzo", vm.titulo)
        assertEquals(-33.0, vm.lat!!, 0.0001)
        vm.nuevo()
        assertNull(vm.editandoId)
        assertEquals("", vm.titulo)
        assertNull(vm.lat)
    }

    @Test
    fun `setUsuario vacia la lista del usuario anterior`() {
        coEvery { repo.listar(correo) } returns listOf(gasto)
        val vm = vm()
        vm.cargar()
        assertEquals(1, vm.gastos.value.size)
        vm.setUsuario("otro@duoc.cl")
        assertTrue(vm.gastos.value.isEmpty())
    }
}

class DolarViewModelTest {
    @get:Rule val mainRule = MainDispatcherRule()

    private val repo = mockk<IndicadorRepository>()

    @Test
    fun `cargar guarda el valor del dolar`() {
        coEvery { repo.dolarActual() } returns 950.0
        val vm = DolarViewModel(repo)
        vm.cargar()
        assertEquals(950.0, vm.valor!!, 0.0001)
        assertNull(vm.error)
    }

    @Test
    fun `si la API externa falla la app no se rompe`() {
        coEvery { repo.dolarActual() } throws RuntimeException("sin internet")
        val vm = DolarViewModel(repo)
        vm.cargar()
        assertNull(vm.valor)
        assertEquals("Dólar no disponible", vm.error)
    }
}
