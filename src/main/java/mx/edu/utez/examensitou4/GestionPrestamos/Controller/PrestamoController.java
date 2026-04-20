package mx.edu.utez.examensitou4.GestionPrestamos.Controller;


import lombok.RequiredArgsConstructor;
import mx.edu.utez.examensitou4.GestionPrestamos.DTO.PrestamoDTO;
import mx.edu.utez.examensitou4.GestionPrestamos.DTO.PrestamoResponseDTO;
import mx.edu.utez.examensitou4.GestionPrestamos.Entity.Equipo;
import mx.edu.utez.examensitou4.GestionPrestamos.Service.PrestamoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/prestamos")
@RequiredArgsConstructor
public class PrestamoController {

    private final PrestamoService prestamoService;

    @PostMapping("/solicitar")
    public ResponseEntity<PrestamoResponseDTO> solicitarPrestamo(@RequestBody PrestamoDTO dto) {
        PrestamoResponseDTO response = prestamoService.solicitarPrestamo(dto);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/aprobar/{id}")
    public ResponseEntity<PrestamoResponseDTO> aprobarPrestamo(@PathVariable Long id) {
        PrestamoResponseDTO response = prestamoService.aprobarPrestamo(id);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/rechazar/{id}")
    public ResponseEntity<PrestamoResponseDTO> rechazarPrestamo(@PathVariable Long id) {
        PrestamoResponseDTO response = prestamoService.rechazarPrestamo(id);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/devolver/{id}")
    public ResponseEntity<PrestamoResponseDTO> registrarDevolucion(@PathVariable Long id) {
        PrestamoResponseDTO response = prestamoService.registrarDevolucion(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/equipos/buscar")
    public ResponseEntity<List<Equipo>> buscarEquipoDisponible(@RequestParam String nombre) {
        List<Equipo> equipos = prestamoService.buscarEquipoDisponiblePorNombre(nombre);
        return ResponseEntity.ok(equipos);
    }
}

