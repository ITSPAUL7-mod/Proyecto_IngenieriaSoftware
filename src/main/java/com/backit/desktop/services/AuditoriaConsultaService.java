package com.backit.desktop.services;

import com.backit.desktop.repositories.AuditoriaRepository;
import com.backit.desktop.repositories.ErrorSistemaRepository;
import model.sistema.AuditoriaSistema;
import model.sistema.ErrorSistema;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

/** Consultas de auditoría y errores para la interfaz: la UI solo habla con servicios. */
@Service
public class AuditoriaConsultaService {

    private final AuditoriaRepository auditoria;
    private final ErrorSistemaRepository errores;

    public AuditoriaConsultaService(AuditoriaRepository auditoria, ErrorSistemaRepository errores) {
        this.auditoria = auditoria;
        this.errores = errores;
    }

    @Transactional(readOnly = true)
    public List<AuditoriaSistema> auditoriaReciente(String filtro) {
        String f = filtro == null ? "" : filtro.trim().toLowerCase(Locale.ROOT);
        return auditoria.findAllByOrderByCreadoEnDesc().stream()
                .filter(a -> f.isBlank()
                        || a.getAccion().toLowerCase(Locale.ROOT).contains(f)
                        || (a.getUsuario() != null
                                && a.getUsuario().getCorreo().toLowerCase(Locale.ROOT).contains(f)))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ErrorSistema> erroresRecientes() {
        return errores.findAllByOrderByCreadoEnDesc();
    }
}
