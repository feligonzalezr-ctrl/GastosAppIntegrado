package cl.duoc.gastos.gastos;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/gastos")
public class GastoController {

    private final GastoRepository repo;
    private final UsuarioClient usuarios;

    public GastoController(GastoRepository repo, UsuarioClient usuarios) {
        this.repo = repo;
        this.usuarios = usuarios;
    }

    /** GET /api/gastos/ping  ->  para comprobar que el servicio está encendido. */
    @GetMapping("/ping")
    public Map<String, String> ping() {
        return Map.of("estado", "ok");
    }

    /** GET /api/gastos?usuarioEmail=f@duoc.cl  ->  gastos de ese usuario (nuevo primero) */
    @GetMapping
    public List<Gasto> listar(@RequestParam String usuarioEmail) {
        return repo.findByUsuarioEmailOrderByFechaDesc(usuarioEmail.trim().toLowerCase());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Gasto> obtener(@PathVariable Long id) {
        return repo.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /** POST /api/gastos  ->  201 con el gasto creado (con su id) */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Gasto crear(@Valid @RequestBody Gasto gasto) {
        gasto.setUsuarioEmail(gasto.getUsuarioEmail().trim().toLowerCase());
        validarUsuario(gasto.getUsuarioEmail());
        gasto.setId(null); // la app envía id=0: se fuerza a crear uno nuevo
        return repo.save(gasto);
    }

    /** PUT /api/gastos/{id}  ->  200 actualizado | 404 no existe | 403 el gasto es de otro usuario */
    @PutMapping("/{id}")
    public ResponseEntity<Gasto> actualizar(@PathVariable Long id, @Valid @RequestBody Gasto datos) {
        String email = datos.getUsuarioEmail().trim().toLowerCase();
        return repo.findById(id)
                .map(existente -> {
                    if (!existente.getUsuarioEmail().equals(email)) {
                        return ResponseEntity.status(HttpStatus.FORBIDDEN).<Gasto>build();
                    }
                    existente.setTitulo(datos.getTitulo());
                    existente.setMonto(datos.getMonto());
                    existente.setCategoria(datos.getCategoria());
                    existente.setFecha(datos.getFecha());
                    existente.setFotoUri(datos.getFotoUri());
                    existente.setLat(datos.getLat());
                    existente.setLng(datos.getLng());
                    return ResponseEntity.ok(repo.save(existente));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    /** DELETE /api/gastos/{id}  ->  204 eliminado | 404 no existe */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        if (!repo.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        repo.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private void validarUsuario(String email) {
        if (!usuarios.existe(email)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El usuario " + email + " no existe");
        }
    }
}
