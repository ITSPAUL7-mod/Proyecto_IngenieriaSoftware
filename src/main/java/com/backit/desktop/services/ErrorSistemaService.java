package com.backit.desktop.services;

import com.backit.desktop.repositories.ErrorSistemaRepository;
import com.backit.desktop.security.SesionActual;
import com.backit.desktop.utils.Origen;
import model.sistema.ErrorSistema;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.time.OffsetDateTime;

/** Sprint 7 - persistencia controlada de errores técnicos. */
@Service
public class ErrorSistemaService {

    private final ErrorSistemaRepository errores;
    private final SesionActual sesion;

    public ErrorSistemaService(ErrorSistemaRepository errores, SesionActual sesion) {
        this.errores = errores;
        this.sesion = sesion;
    }

    @Transactional
    public void registrar(Exception e, String modulo) {
        ErrorSistema error = new ErrorSistema();
        String clazz = e.getClass().getSimpleName().toUpperCase();
        error.setCodigoError(clazz.substring(0, Math.min(60, clazz.length())));
        String mensaje = e.getMessage() == null ? clazz : e.getMessage();
        error.setMensajeError(mensaje.substring(0, Math.min(4000, mensaje.length())));
        error.setTrazaPila(traza(e));
        error.setModulo(modulo == null || modulo.isBlank() ? "APP" :
                modulo.substring(0, Math.min(80, modulo.length())));
        error.setOrigen(Origen.actual());
        error.setUsuario(sesion.usuario().orElse(null));
        error.setCreadoEn(OffsetDateTime.now());
        errores.save(error);
    }

    private String traza(Exception e) {
        StringWriter sw = new StringWriter();
        e.printStackTrace(new PrintWriter(sw));
        String traza = sw.toString();
        return traza.substring(0, Math.min(4000, traza.length()));
    }
}
