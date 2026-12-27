package com.backit.desktop.services;

import com.backit.desktop.repositories.HistorialEstadoRepository;
import com.backit.desktop.security.SesionActual;
import model.sistema.HistorialEstado;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;

/** Sprint 7 - registro consultable de transiciones de estado. */
@Service
public class HistorialEstadoService {

    private final HistorialEstadoRepository historial;
    private final SesionActual sesion;

    public HistorialEstadoService(HistorialEstadoRepository historial, SesionActual sesion) {
        this.historial = historial;
        this.sesion = sesion;
    }

    @Transactional
    public void registrar(String entidad, Object registroId, String anterior, String nuevo, String motivo) {
        HistorialEstado h = new HistorialEstado();
        h.setUsuario(sesion.usuario().orElse(null));
        h.setEntidad(entidad);
        h.setRegistroId(String.valueOf(registroId));
        h.setEstadoAnterior(anterior);
        h.setEstadoNuevo(nuevo);
        h.setMotivo(motivo == null || motivo.isBlank() ? null :
                motivo.substring(0, Math.min(500, motivo.length())));
        h.setCreadoEn(OffsetDateTime.now());
        historial.save(h);
    }

    @Transactional(readOnly = true)
    public List<HistorialEstado> deRegistro(String entidad, Long registroId) {
        return historial.findByEntidadAndRegistroIdOrderByCreadoEnDesc(entidad, String.valueOf(registroId));
    }
}
