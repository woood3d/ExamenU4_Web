package mx.edu.utez.examensitou4.GestionPrestamos.Repository;


import mx.edu.utez.examensitou4.GestionPrestamos.Entity.Prestamo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface PrestamoRepository extends JpaRepository<Prestamo, Long> {
    List<Prestamo> findByUsuarioIdAndEstadoIn(Long usuarioId, List<String> estados);

    List<Prestamo> findByUsuarioIdAndEstadoIn(Long usuarioId, Collection<Prestamo.Estado> estados);
}
