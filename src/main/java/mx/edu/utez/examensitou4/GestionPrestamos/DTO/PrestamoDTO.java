package mx.edu.utez.examensitou4.GestionPrestamos.DTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PrestamoDTO {

    private Long usuarioId;
    private Long equipoId;
    private LocalDate fechaSolicitud;
}