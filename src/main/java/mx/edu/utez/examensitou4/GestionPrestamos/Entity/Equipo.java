package mx.edu.utez.examensitou4.GestionPrestamos.Entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "equipos")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Equipo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombre;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoEquipo tipo;

    @Column(nullable = false)
    private Boolean disponible;

    public enum TipoEquipo {
        LAPTOP, PROYECTOR, TABLET, MONITOR, MOUSE, TECLADO, IMPRESORA, OTRO
    }
}