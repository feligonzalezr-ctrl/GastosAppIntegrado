package cl.duoc.gastos

import cl.duoc.gastos.util.Conversor
import cl.duoc.gastos.util.Validador
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ValidadorTest {

    // ---- nombre ----
    @Test fun `nombre valido`() = assertNull(Validador.nombre("Felipe"))
    @Test fun `nombre vacio es obligatorio`() = assertEquals("El nombre es obligatorio", Validador.nombre("  "))
    @Test fun `nombre muy corto`() = assertEquals("Mínimo 3 caracteres", Validador.nombre("ab"))

    // ---- email ----
    @Test fun `email valido`() = assertNull(Validador.email("felipe@duocuc.cl"))
    @Test fun `email vacio`() = assertEquals("El correo es obligatorio", Validador.email(""))
    @Test fun `email con formato invalido`() {
        assertEquals("Formato de correo inválido", Validador.email("felipe"))
        assertEquals("Formato de correo inválido", Validador.email("felipe@duoc"))
    }

    // ---- clave ----
    @Test fun `clave valida`() = assertNull(Validador.clave("clave123"))
    @Test fun `clave vacia`() = assertEquals("La contraseña es obligatoria", Validador.clave(""))
    @Test fun `clave corta`() = assertEquals("Mínimo 6 caracteres", Validador.clave("ab1"))
    @Test fun `clave sin numero`() = assertEquals("Debe incluir al menos un número", Validador.clave("abcdefgh"))

    // ---- titulo ----
    @Test fun `titulo valido`() = assertNull(Validador.titulo("Almuerzo"))
    @Test fun `titulo vacio`() = assertNotNull(Validador.titulo(""))
    @Test fun `titulo corto`() = assertEquals("Mínimo 3 caracteres", Validador.titulo("ab"))

    // ---- monto ----
    @Test fun `monto valido con punto o coma`() {
        assertNull(Validador.monto("5000"))
        assertNull(Validador.monto("2500,50"))
    }
    @Test fun `monto vacio`() = assertEquals("El monto es obligatorio", Validador.monto(""))
    @Test fun `monto no numerico`() = assertEquals("Ingresa un número válido", Validador.monto("abc"))
    @Test fun `monto cero o negativo`() {
        assertEquals("Debe ser mayor a 0", Validador.monto("0"))
        assertEquals("Debe ser mayor a 0", Validador.monto("-5"))
    }

    // ---- categoria ----
    @Test fun `categoria seleccionada`() = assertNull(Validador.categoria("Comida"))
    @Test fun `categoria sin seleccionar`() = assertEquals("Selecciona una categoría", Validador.categoria(""))

    // ---- conversor (usa el valor de la API externa) ----
    @Test fun `conversor clp a usd`() = assertEquals(10.0, Conversor.clpAUsd(9500.0, 950.0), 0.0001)
    @Test fun `conversor con dolar invalido devuelve cero`() {
        assertEquals(0.0, Conversor.clpAUsd(9500.0, 0.0), 0.0)
        assertEquals(0.0, Conversor.clpAUsd(9500.0, -1.0), 0.0)
    }
}
