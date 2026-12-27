package com.backit.desktop.dto;

import java.util.UUID;

/** Sprint 7 - resultado de validar el QR antes de registrar una entrega. */
public record ValidacionQrDto(
        Long objetoId,
        String titulo,
        UUID codigoQr,
        String estadoObjeto,
        Long reclamacionId,
        String estadoReclamacion,
        String solicitante) {
}
