package mx.edu.utez.examensitou4.GestionPrestamos.Repository;

import mx.edu.utez.examensitou4.GestionPrestamos.Entity.Equipo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EquipoRepository extends JpaRepository<Equipo, Long> {
    Optional<Equipo> findByNombreAndDisponible(String nombre, Boolean disponible);
    List<Equipo> findByNombreContainsAndDisponible(String nombre, Boolean disponible);
}
