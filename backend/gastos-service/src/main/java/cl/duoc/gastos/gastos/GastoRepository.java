package cl.duoc.gastos.gastos;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GastoRepository extends JpaRepository<Gasto, Long> {

    /** Gastos de un usuario, del más nuevo al más antiguo. */
    List<Gasto> findByUsuarioEmailOrderByFechaDesc(String usuarioEmail);
}
