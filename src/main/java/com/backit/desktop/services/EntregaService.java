package com.backit.desktop.services;

import com.backit.desktop.audit.AuditoriaService;
import com.backit.desktop.dto.ValidacionQrDto;
import com.backit.desktop.exceptions.AccesoDenegadoException;
import com.backit.desktop.exceptions.ValidacionException;
import com.backit.desktop.qr.QrService;
import com.backit.desktop.repositories.ObjetoEncontradoRepository;
import com.backit.desktop.repositories.ReclamacionRepository;
import com.backit.desktop.repositories.ValoracionServicioRepository;
import com.backit.desktop.security.AutorizacionService;
import com.backit.desktop.security.PermisoCodigo;
import com.backit.desktop.security.SesionActual;
import model.operativo.ObjetoEncontrado;
import model.reclamacion.Reclamacion;
import model.reclamacion.ValoracionServicio;
import model.seguridad.Usuario;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;

/** Sprint 7 - entrega física verificada e historial de estados. */
@Service
public class EntregaService {

    private final ObjetoEncontradoRepository objetos;
    private final ReclamacionRepository reclamaciones;
    private final ValoracionServicioRepository valoraciones;
    private final QrService qr;
    private final AutorizacionService autorizacion;
    private final SesionActual sesion;
    private final AuditoriaService auditoria;
    private final NotificacionService notificaciones;
    private final HistorialEstadoService historial;

    public EntregaService(ObjetoEncontradoRepository objetos, ReclamacionRepository reclamaciones,
                          ValoracionServicioRepository valoraciones, QrService qr,
                          AutorizacionService autorizacion, SesionActual sesion,
                          AuditoriaService auditoria, NotificacionService notificaciones,
                          HistorialEstadoService historial) {
        this.objetos = objetos;
        this.reclamaciones = reclamaciones;
        this.valoraciones = valoraciones;
        this.qr = qr;
        this.autorizacion = autorizacion;
        this.sesion = sesion;
        this.auditoria = auditoria;
        this.notificaciones = notificaciones;
        this.historial = historial;
    }

    /** Valida el token del QR: solo se entrega un objeto con reclamación aprobada. */
    @Transactional(readOnly = true)
    public ValidacionQrDto validar(String token) {
        autorizacion.requerir(PermisoCodigo.ENTREGA_REGISTRAR);
        if (token == null || token.isBlank()) {
            throw new ValidacionException("Ingrese el código QR del objeto.");
        }
        UUID codigo;
        try {
            codigo = UUID.fromString(token.trim());
        } catch (IllegalArgumentException e) {
            throw new ValidacionException("El código QR no es un UUID válido.");
        }

        ObjetoEncontrado objeto = objetos.findByCodigoQr(codigo)
                .orElseThrow(() -> new ValidacionException("No existe un objeto con ese código QR."));
        Reclamacion r = reclamaciones.findByCoincidenciaObjetoEncontradoId(objeto.getId())
                .orElseThrow(() -> new ValidacionException("El objeto no tiene una reclamación asociada."));

        if ("ENTREGADO".equals(objeto.getEstado())) {
            throw new ValidacionException("Ese objeto ya fue entregado.");
        }
        if (!"RECLAMADO".equals(objeto.getEstado()) || !"APROBADA".equals(r.getEstado())) {
            throw new ValidacionException("El objeto aún no tiene una reclamación aprobada; no se puede entregar.");
        }

        Usuario solicitante = r.getUsuarioSolicitante();
        return new ValidacionQrDto(objeto.getId(), objeto.getTitulo(), objeto.getCodigoQr(),
                objeto.getEstado(), r.getId(), r.getEstado(),
                solicitante == null ? "" : solicitante.getNombre() + " " + solicitante.getApellido());
    }

    @Transactional
    public void confirmarEntrega(Long objetoId) {
        autorizacion.requerir(PermisoCodigo.ENTREGA_REGISTRAR);
        ObjetoEncontrado objeto = objetos.findById(objetoId)
                .orElseThrow(() -> new ValidacionException("El objeto no existe."));
        Reclamacion r = reclamaciones.findByCoincidenciaObjetoEncontradoId(objetoId)
                .orElseThrow(() -> new ValidacionException("El objeto no tiene reclamación asociada."));
        if (!"RECLAMADO".equals(objeto.getEstado()) || !"APROBADA".equals(r.getEstado())) {
            throw new ValidacionException("Solo se pueden entregar objetos con reclamación aprobada.");
        }

        Usuario actor = sesion.requerirUsuario();
        String anterior = objeto.getEstado();
        OffsetDateTime ahora = OffsetDateTime.now();
        objeto.setEstado("ENTREGADO");
        objetos.save(objeto);
        r.setEstado("ENTREGADA");
        r.setFechaResolucion(ahora);
        reclamaciones.save(r);

        historial.registrar("objeto_encontrado", objeto.getId(), anterior, "ENTREGADO",
                "Entrega física verificada por " + actor.getNombre() + " " + actor.getApellido());
        auditoria.registrar(actor, "ENTREGA_REGISTRADA", "objeto_encontrado", objeto.getId(),
                Map.of("reclamacionId", r.getId(), "codigoQr", objeto.getCodigoQr().toString()));
        notificaciones.notificar(r.getUsuarioSolicitante(), "Entrega registrada",
                "Se registró la entrega física de «" + objeto.getTitulo() + "». Gracias por usar BackIt.",
                "ENTREGA");
    }

    @Transactional
    public ValoracionServicio valorar(Long reclamacionId, Short calificacion, String comentario) {
        Usuario actor = sesion.requerirUsuario();
        boolean dueno = reclamaciones.findById(reclamacionId)
                .map(r -> r.getUsuarioSolicitante() != null
                        && r.getUsuarioSolicitante().getId().equals(actor.getId()))
                .orElse(false);
        if (!dueno && !sesion.tienePermiso(PermisoCodigo.VALORACION_CREAR)) {
            throw new AccesoDenegadoException("No puede valorar esta entrega.");
        }
        if (calificacion == null || calificacion < 1 || calificacion > 5) {
            throw new ValidacionException("La calificación debe estar entre 1 y 5.");
        }
        Reclamacion r = reclamaciones.findById(reclamacionId)
                .orElseThrow(() -> new ValidacionException("La reclamación no existe."));
        if (!"ENTREGADA".equals(r.getEstado())) {
            throw new ValidacionException("Solo se puede valorar una entrega ya registrada.");
        }
        if (valoraciones.findByReclamacionId(reclamacionId).isPresent()) {
            throw new ValidacionException("Esta entrega ya fue valorada.");
        }

        OffsetDateTime ahora = OffsetDateTime.now();
        ValoracionServicio v = new ValoracionServicio();
        v.setReclamacion(r);
        v.setUsuario(actor);
        v.setCalificacion(calificacion);
        v.setComentario(comentario == null || comentario.isBlank() ? null :
                comentario.substring(0, Math.min(500, comentario.length())));
        v.setFechaValoracion(ahora);
        v.setCreadoEn(ahora);
        valoraciones.save(v);
        auditoria.registrar(actor, "VALORACION_CREAR", "valoracion_servicio", v.getId(),
                Map.of("reclamacionId", reclamacionId, "calificacion", calificacion));
        return v;
    }

    /** Las clases de QrService.leer y el repository findByCodigoQr ya están listas para lectura de PNG. */
    public ValidacionQrDto validarImagen(byte[] png) {
        UUID codigo = qr.leer(png).orElseThrow(() ->
                new ValidacionException("No se pudo leer un QR válido en la imagen."));
        return validar(codigo.toString());
    }
}
