package cl.duoc.gastos.usuarios;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

/** Tabla USUARIO. El correo (en minúsculas) es la clave primaria. */
@Entity
public class Usuario {

    @Id
    private String email;

    private String nombre;

    /** Contraseña cifrada con BCrypt (nunca se guarda en texto plano). */
    private String claveHash;

    public Usuario() {
    }

    public Usuario(String email, String nombre, String claveHash) {
        this.email = email;
        this.nombre = nombre;
        this.claveHash = claveHash;
    }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getClaveHash() { return claveHash; }
    public void setClaveHash(String claveHash) { this.claveHash = claveHash; }
}
