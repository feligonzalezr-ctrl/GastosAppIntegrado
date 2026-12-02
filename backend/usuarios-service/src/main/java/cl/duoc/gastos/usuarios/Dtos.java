package cl.duoc.gastos.usuarios;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Objetos que viajan en el JSON (lo que envía y recibe la app). */
public final class Dtos {

    private Dtos() {
    }

    public record RegistroRequest(
            @NotBlank(message = "El nombre es obligatorio") @Size(min = 3, message = "Mínimo 3 caracteres") String nombre,
            @NotBlank(message = "El correo es obligatorio") @Email(message = "Correo inválido") String email,
            @NotBlank(message = "La contraseña es obligatoria") @Size(min = 6, message = "Mínimo 6 caracteres") String clave) {
    }

    public record LoginRequest(
            @NotBlank String email,
            @NotBlank String clave) {
    }

    /** Respuesta: nunca incluye la contraseña. */
    public record UsuarioResponse(String email, String nombre) {
    }
}
