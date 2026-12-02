package cl.duoc.gastos.util

object Conversor {
    /** Convierte pesos chilenos a dólares. Si el valor del dólar es inválido devuelve 0. */
    fun clpAUsd(clp: Double, valorDolar: Double): Double =
        if (valorDolar <= 0.0) 0.0 else clp / valorDolar
}
