package com.backit.desktop.services;

import com.backit.desktop.repositories.HistorialEstadoRepository;
import com.backit.desktop.security.SesionActual;
import model.seguridad.Usuario;
import model.sistema.HistorialEstado;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class HistorialEstadoServiceTest {

    private final HistorialEstadoRepository repo = mock(HistorialEstadoRepository.class);
    private final SesionActual sesion = mock(SesionActual.class);
    private HistorialEstadoService service;

    @BeforeEach
    void setUp() {
        service = new HistorialEstadoService(repo, sesion);
        Usuario u = new Usuario();
        u.setId(10L);
        when(sesion.usuario()).thenReturn(Optional.of(u));
    }

    @Test
    void registrarGuardaActorYEstados() {
        service.registrar("objeto_encontrado", 100L, "RECLAMADO", "ENTREGADO", "Entrega verificada");
        verify(repo).save(argThat(h ->
                h.getUsuario().getId().equals(10L)
                        && "RECLAMADO".equals(h.getEstadoAnterior())
                        && "ENTREGADO".equals(h.getEstadoNuevo())));
    }

    @Test
    void deRegistroConsultaPorEntidadEId() {
        when(repo.findByEntidadAndRegistroIdOrderByCreadoEnDesc("objeto_encontrado", "100"))
                .thenReturn(List.of());
        assertEquals(0, service.deRegistro("objeto_encontrado", 100L).size());
    }
}
