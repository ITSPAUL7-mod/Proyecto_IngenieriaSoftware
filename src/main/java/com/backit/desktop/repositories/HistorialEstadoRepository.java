package com.backit.desktop.repositories;

import model.sistema.HistorialEstado;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HistorialEstadoRepository extends JpaRepository<HistorialEstado, Long> {

    List<HistorialEstado> findByEntidadAndRegistroIdOrderByCreadoEnDesc(String entidad, String registroId);
}
