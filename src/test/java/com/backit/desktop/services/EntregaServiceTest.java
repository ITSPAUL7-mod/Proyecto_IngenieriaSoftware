package com.backit.desktop.services;

import com.backit.desktop.audit.AuditoriaService;
import com.backit.desktop.dto.ValidacionQrDto;
import com.backit.desktop.exceptions.ValidacionException;
import com.backit.desktop.qr.QrService;
import com.backit.desktop.repositories.ObjetoEncontradoRepository;
import com.backit.desktop.repositories.ReclamacionRepository;
import com.backit.desktop.repositories.ValoracionServicioRepository;
import com.backit.desktop.security.AutorizacionService;
import com.backit.desktop.security.SesionActual;
import model.operativo.Coincidencia;
import model.operativo.ObjetoEncontrado;
import model.reclamacion.Reclamacion;
import model.seguridad.Institucion;
import model.seguridad.Usuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class EntregaServiceTest {

    private final ObjetoEncontradoRepository objetos = mock(ObjetoEncontradoRepository.class);
    private final ReclamacionRepository reclamaciones = mock(ReclamacionRepository.class);
    private final ValoracionServicioRepository valoraciones = mock(ValoracionServicioRepository.class);
    private final QrService qr = mock(QrService.class);
    private final AutorizacionService autorizacion = mock(AutorizacionService.class);
    private final SesionActual sesion = mock(SesionActual.class);
    private final AuditoriaService auditoria = mock(AuditoriaService.class);
    private final NotificacionService notificaciones = mock(NotificacionService.class);
    private final HistorialEstadoService historial = mock(HistorialEstadoService.class);

    private EntregaService service;
    private ObjetoEncontrado objeto;
    private Reclamacion reclamacion;
    private Usuario solicitante;
    private UUID codigo;

    @BeforeEach
    void setUp() {
        service = new EntregaService(objetos, reclamaciones, valoraciones, qr, autorizacion,
                sesion, auditoria, notificaciones, historial);

        Institucion sede = new Institucion();
        sede.setId(1L);
        solicitante = new Usuario();
        solicitante.setId(10L);
        solicitante.setNombre("Ana");
        solicitante.setApellido("Lopez");
        when(sesion.requerirUsuario()).thenReturn(solicitante);

        codigo = UUID.randomUUID();
        objeto = new ObjetoEncontrado();
        objeto.setId(100L);
        objeto.setTitulo("Laptop Lenovo ThinkPad T480");
        objeto.setEstado("RECLAMADO");
        objeto.setInstitucion(sede);
        objeto.setCodigoQr(codigo);

        Coincidencia coincidencia = new Coincidencia();
        coincidencia.setObjetoEncontrado(objeto);
        reclamacion = new Reclamacion();
        reclamacion.setId(5L);
        reclamacion.setEstado("APROBADA");
        reclamacion.setCoincidencia(coincidencia);
        reclamacion.setUsuarioSolicitante(solicitante);

        when(objetos.findByCodigoQr(codigo)).thenReturn(Optional.of(objeto));
        when(objetos.findById(100L)).thenReturn(Optional.of(objeto));
        when(reclamaciones.findByCoincidenciaObjetoEncontradoId(100L)).thenReturn(Optional.of(reclamacion));
        when(reclamaciones.findById(5L)).thenReturn(Optional.of(reclamacion));
        when(valoraciones.findByReclamacionId(5L)).thenReturn(Optional.empty());
    }

    @Test
    void validarTokenDevuelveDatosDelObjeto() {
        ValidacionQrDto dto = service.validar(codigo.toString());

        assertEquals(100L, dto.objetoId());
        assertEquals("RECLAMADO", dto.estadoObjeto());
        assertEquals("APROBADA", dto.estadoReclamacion());
        assertEquals("Ana Lopez", dto.solicitante());
    }

    @Test
    void validarRechazaUuidInvalido() {
        assertThrows(ValidacionException.class, () -> service.validar("no-es-un-uuid"));
    }

    @Test
    void validarRechazaObjetoSinAprobacion() {
        objeto.setEstado("EN_CUSTODIA");
        assertThrows(ValidacionException.class, () -> service.validar(codigo.toString()));
    }

    @Test
    void confirmarEntregaCambiaEstadosYAudiya() {
        service.confirmarEntrega(100L);

        assertEquals("ENTREGADO", objeto.getEstado());
        assertEquals("ENTREGADA", reclamacion.getEstado());
        verify(historial).registrar(eq("objeto_encontrado"), eq(100L), eq("RECLAMADO"), eq("ENTREGADO"), any());
        verify(auditoria).registrar(any(), eq("ENTREGA_REGISTRADA"), eq("objeto_encontrado"), eq(100L), any());
        verify(notificaciones).notificar(eq(solicitante), eq("Entrega registrada"), any(), eq("ENTREGA"));
    }

    @Test
    void valorarRechazaCalificacionFueraDeRango() {
        reclamacion.setEstado("ENTREGADA");
        assertThrows(ValidacionException.class, () -> service.valorar(5L, (short) 6, "x"));
    }

    @Test
    void valorarGuardaLaCalificacion() {
        reclamacion.setEstado("ENTREGADA");
        service.valorar(5L, (short) 5, "Excelente servicio");

        verify(valoraciones).save(any());
        verify(auditoria).registrar(any(), eq("VALORACION_CREAR"), eq("valoracion_servicio"), any(), any());
    }
}
