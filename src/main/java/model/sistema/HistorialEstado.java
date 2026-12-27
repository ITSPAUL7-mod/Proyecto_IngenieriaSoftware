package model.sistema;

import jakarta.persistence.*;
import lombok.Data;
import model.seguridad.Usuario;
import java.time.OffsetDateTime;

/** Sprint 7 - historial de cambios de estado de objetos y reclamaciones. */
@Data
@Entity
@Table(name = "historial_estado")
public class HistorialEstado {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne @JoinColumn(name = "usuario_id") private Usuario usuario;
    @Column(length = 60, nullable = false) private String entidad;
    @Column(name = "registro_id", length = 80, nullable = false) private String registroId;
    @Column(name = "estado_anterior", length = 30) private String estadoAnterior;
    @Column(name = "estado_nuevo", length = 30, nullable = false) private String estadoNuevo;
    @Column(length = 500) private String motivo;
    @Column(name = "creado_en") private OffsetDateTime creadoEn;
}
