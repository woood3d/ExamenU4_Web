package mx.edu.utez.examensitou4.GestionPrestamos.Service;

import lombok.RequiredArgsConstructor;
import mx.edu.utez.examensitou4.GestionPrestamos.DTO.PrestamoDTO;
import mx.edu.utez.examensitou4.GestionPrestamos.DTO.PrestamoResponseDTO;
import mx.edu.utez.examensitou4.GestionPrestamos.Entity.Equipo;
import mx.edu.utez.examensitou4.GestionPrestamos.Entity.Prestamo;
import mx.edu.utez.examensitou4.GestionPrestamos.Entity.Usuario;
import mx.edu.utez.examensitou4.GestionPrestamos.Repository.EquipoRepository;
import mx.edu.utez.examensitou4.GestionPrestamos.Repository.PrestamoRepository;
import mx.edu.utez.examensitou4.GestionPrestamos.Repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PrestamoService {

    private final PrestamoRepository prestamoRepository;
    private final UsuarioRepository usuarioRepository;
    private final EquipoRepository equipoRepository;

    private static final int MAX_PRESTAMOS_ACTIVOS = 2;

    @Transactional
    public PrestamoResponseDTO solicitarPrestamo(PrestamoDTO dto) {
        PrestamoResponseDTO response = new PrestamoResponseDTO();
        response.setFechaSolicitud(dto.getFechaSolicitud());
        response.setUsuarioId(dto.getUsuarioId());
        response.setEquipoId(dto.getEquipoId());

        // Validación 1: Usuario existe y está activo
        Optional<Usuario> usuarioOpt = usuarioRepository.findById(dto.getUsuarioId());
        if (usuarioOpt.isEmpty()) {
            response.setEstado(Prestamo.Estado.RECHAZADO.toString());
            response.setMensaje("Usuario no encontrado");
            return response;
        }

        Usuario usuario = usuarioOpt.get();
        if (!usuario.getActivo()) {
            response.setEstado(Prestamo.Estado.RECHAZADO.toString());
            response.setMensaje("Usuario no está activo");
            return response;
        }

        // Validación 2: Equipo existe y está disponible
        Optional<Equipo> equipoOpt = equipoRepository.findById(dto.getEquipoId());
        if (equipoOpt.isEmpty()) {
            response.setEstado(Prestamo.Estado.RECHAZADO.toString());
            response.setMensaje("Equipo no encontrado");
            return response;
        }

        Equipo equipo = equipoOpt.get();
        if (!equipo.getDisponible()) {
            response.setEstado(Prestamo.Estado.RECHAZADO.toString());
            response.setMensaje("Equipo no está disponible");
            return response;
        }

        // Validación 3: Usuario no tiene más de 2 préstamos activos
        List<Prestamo> prestamosActivos = prestamoRepository.findByUsuarioIdAndEstadoIn(
                dto.getUsuarioId(),
                Arrays.asList(
                        Prestamo.Estado.SOLICITADO.toString(),
                        Prestamo.Estado.APROBADO.toString()
                )
        );

        if (prestamosActivos.size() >= MAX_PRESTAMOS_ACTIVOS) {
            response.setEstado(Prestamo.Estado.RECHAZADO.toString());
            response.setMensaje("Usuario tiene demasiados préstamos activos (máximo 2)");
            return response;
        }

        // Si todas las validaciones pasan, crear el préstamo con estado SOLICITADO
        Prestamo prestamo = Prestamo.builder()
                .usuario(usuario)
                .equipo(equipo)
                .fechaSolicitud(dto.getFechaSolicitud() != null ? dto.getFechaSolicitud() : LocalDate.now())
                .estado(Prestamo.Estado.SOLICITADO)
                .build();

        prestamo = prestamoRepository.save(prestamo);

        response.setId(prestamo.getId());
        response.setEstado(prestamo.getEstado().toString());
        response.setMensaje("Préstamo solicitado exitosamente");

        return response;
    }

    @Transactional
    public PrestamoResponseDTO aprobarPrestamo(Long idPrestamo) {
        PrestamoResponseDTO response = new PrestamoResponseDTO();

        Optional<Prestamo> prestamoOpt = prestamoRepository.findById(idPrestamo);
        if (prestamoOpt.isEmpty()) {
            response.setMensaje("Préstamo no encontrado");
            return response;
        }

        Prestamo prestamo = prestamoOpt.get();

        // Validación: Solo se pueden aprobar préstamos en estado SOLICITADO
        if (prestamo.getEstado() != Prestamo.Estado.SOLICITADO) {
            response.setEstado(prestamo.getEstado().toString());
            response.setMensaje("Solo se pueden aprobar préstamos en estado SOLICITADO");
            return response;
        }

        // Cambiar estado a APROBADO
        prestamo.setEstado(Prestamo.Estado.APROBADO);

        // Marcar equipo como NO disponible
        Equipo equipo = prestamo.getEquipo();
        equipo.setDisponible(false);
        equipoRepository.save(equipo);

        prestamo = prestamoRepository.save(prestamo);

        response.setId(prestamo.getId());
        response.setEstado(prestamo.getEstado().toString());
        response.setMensaje("Préstamo aprobado exitosamente");

        return response;
    }

    @Transactional
    public PrestamoResponseDTO registrarDevolucion(Long idPrestamo) {
        PrestamoResponseDTO response = new PrestamoResponseDTO();

        Optional<Prestamo> prestamoOpt = prestamoRepository.findById(idPrestamo);
        if (prestamoOpt.isEmpty()) {
            response.setMensaje("Préstamo no encontrado");
            return response;
        }

        Prestamo prestamo = prestamoOpt.get();

        // Cambiar estado a DEVUELTO
        prestamo.setEstado(Prestamo.Estado.DEVUELTO);
        prestamo.setFechaDevolucion(LocalDate.now());

        // Marcar equipo como disponible
        Equipo equipo = prestamo.getEquipo();
        equipo.setDisponible(true);
        equipoRepository.save(equipo);

        prestamo = prestamoRepository.save(prestamo);

        response.setId(prestamo.getId());
        response.setEstado(prestamo.getEstado().toString());
        response.setFechaDevolucion(prestamo.getFechaDevolucion());
        response.setMensaje("Devolución registrada exitosamente");

        return response;
    }

    @Transactional
    public PrestamoResponseDTO rechazarPrestamo(Long idPrestamo) {
        PrestamoResponseDTO response = new PrestamoResponseDTO();

        Optional<Prestamo> prestamoOpt = prestamoRepository.findById(idPrestamo);
        if (prestamoOpt.isEmpty()) {
            response.setMensaje("Préstamo no encontrado");
            return response;
        }

        Prestamo prestamo = prestamoOpt.get();

        // Validación: Solo si está en SOLICITADO
        if (prestamo.getEstado() != Prestamo.Estado.SOLICITADO) {
            response.setEstado(prestamo.getEstado().toString());
            response.setMensaje("Solo se pueden rechazar préstamos en estado SOLICITADO");
            return response;
        }

        // Cambiar estado a RECHAZADO
        prestamo.setEstado(Prestamo.Estado.RECHAZADO);
        prestamo = prestamoRepository.save(prestamo);

        response.setId(prestamo.getId());
        response.setEstado(prestamo.getEstado().toString());
        response.setMensaje("Préstamo rechazado exitosamente");

        return response;
    }

    public List<Equipo> buscarEquipoDisponiblePorNombre(String nombre) {
        return equipoRepository.findByNombreContainsAndDisponible(nombre, true);
    }
}
