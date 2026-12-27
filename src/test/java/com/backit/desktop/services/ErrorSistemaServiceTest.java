package com.backit.desktop.services;

import com.backit.desktop.repositories.ErrorSistemaRepository;
import com.backit.desktop.security.SesionActual;
import model.sistema.ErrorSistema;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ErrorSistemaServiceTest {

    private final ErrorSistemaRepository repo = mock(ErrorSistemaRepository.class);
    private final SesionActual sesion = mock(SesionActual.class);
    private ErrorSistemaService service;

    @BeforeEach
    void setUp() {
        service = new ErrorSistemaService(repo, sesion);
        when(sesion.usuario()).thenReturn(Optional.empty());
    }

    @Test
    void registrarPersisteCodigoMensajeYTraza() {
        service.registrar(new IllegalStateException("Fallo de prueba"), "UI");
        verify(repo).save(argThat(e ->
                "ILLEGALSTATEEXCEPTION".equals(e.getCodigoError())
                        && "Fallo de prueba".equals(e.getMensajeError())
                        && e.getTrazaPila() != null && !e.getTrazaPila().isBlank()
                        && "UI".equals(e.getModulo())
                        && e.getCreadoEn() != null));
    }
}
