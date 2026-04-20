package mx.edu.utez.examensitou4.GestionPrestamos.Repository;

import mx.edu.utez.examensitou4.GestionPrestamos.Entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByEmail(String email);
}

