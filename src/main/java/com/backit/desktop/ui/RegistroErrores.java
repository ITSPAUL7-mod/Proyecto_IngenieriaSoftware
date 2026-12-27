package com.backit.desktop.ui;

import com.backit.desktop.services.ErrorSistemaService;
import org.springframework.stereotype.Component;

/**
 * Sprint 7 - puente estatico entre Alertas (utilidad no-Spring) y el servicio
 * que persiste errores. Spring lo instancia al arrancar y guarda la referencia.
 */
@Component
public class RegistroErrores {

    private static ErrorSistemaService servicio;

    public RegistroErrores(ErrorSistemaService servicio) {
        RegistroErrores.servicio = servicio;
    }

    public static void registrar(Exception e, String modulo) {
        if (servicio == null) {
            return;
        }
        try {
            servicio.registrar(e, modulo);
        } catch (Exception ignorado) {
            // Nunca debe romperse la UI por fallar al registrar el error.
        }
    }
}
