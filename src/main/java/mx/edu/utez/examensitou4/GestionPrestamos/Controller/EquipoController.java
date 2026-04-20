package mx.edu.utez.examensitou4.GestionPrestamos.Controller;

import lombok.RequiredArgsConstructor;
import mx.edu.utez.examensitou4.GestionPrestamos.Entity.Equipo;
import mx.edu.utez.examensitou4.GestionPrestamos.Repository.EquipoRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/equipos")
@RequiredArgsConstructor
public class EquipoController {

    private final EquipoRepository equipoRepository;

    @GetMapping
    public ResponseEntity<List<Equipo>> obtenerTodos() {
        List<Equipo> equipos = equipoRepository.findAll();
        return ResponseEntity.ok(equipos);
    }

    @PostMapping
    public ResponseEntity<Equipo> crearEquipo(@RequestBody Equipo equipo) {
        Equipo equipoGuardado = equipoRepository.save(equipo);
        return ResponseEntity.status(HttpStatus.CREATED).body(equipoGuardado);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Equipo> obtenerEquipo(@PathVariable Long id) {
        return equipoRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}

