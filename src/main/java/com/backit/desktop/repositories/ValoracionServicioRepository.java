package com.backit.desktop.repositories;

import model.reclamacion.ValoracionServicio;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ValoracionServicioRepository extends JpaRepository<ValoracionServicio, Long> {

    Optional<ValoracionServicio> findByReclamacionId(Long reclamacionId);
}
