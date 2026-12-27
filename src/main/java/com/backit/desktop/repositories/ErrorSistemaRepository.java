package com.backit.desktop.repositories;

import model.sistema.ErrorSistema;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ErrorSistemaRepository extends JpaRepository<ErrorSistema, Long> {

    List<ErrorSistema> findAllByOrderByCreadoEnDesc();
}
