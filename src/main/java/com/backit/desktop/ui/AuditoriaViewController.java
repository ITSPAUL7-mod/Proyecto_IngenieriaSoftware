package com.backit.desktop.ui;

import com.backit.desktop.services.AuditoriaConsultaService;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import model.sistema.AuditoriaSistema;
import model.sistema.ErrorSistema;
import org.springframework.stereotype.Component;

import java.time.format.DateTimeFormatter;

/** Sprint 7 - bitácora y errores reales; la pantalla solo consulta servicios, nunca repositorios. */
@Component
public class AuditoriaViewController {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    @FXML private TextField txtBuscarAuditoria;
    @FXML private TableView<AuditoriaSistema> tvAuditoria;
    @FXML private TableView<ErrorSistema> tvErrores;

    private final AuditoriaConsultaService consulta;

    public AuditoriaViewController(AuditoriaConsultaService consulta) {
        this.consulta = consulta;
    }

    @FXML
    public void initialize() {
        configurarColumnasAuditoria();
        configurarColumnasErrores();
        cargar(null);
    }

    private void configurarColumnasAuditoria() {
        var c = tvAuditoria.getColumns();
        if (c.size() < 5) {
            return;
        }
        AuditoriaViewController.<AuditoriaSistema>setTexto(c.get(0),
                a -> a.getCreadoEn() == null ? "" : FORMATO.format(a.getCreadoEn()));
        AuditoriaViewController.<AuditoriaSistema>setTexto(c.get(1), a -> a.getUsuario() == null ? "-" :
                a.getUsuario().getNombre() + " " + a.getUsuario().getApellido());
        AuditoriaViewController.<AuditoriaSistema>setTexto(c.get(2), AuditoriaSistema::getAccion);
        AuditoriaViewController.<AuditoriaSistema>setTexto(c.get(3), AuditoriaSistema::getEntidadAfectada);
        AuditoriaViewController.<AuditoriaSistema>setTexto(c.get(4), AuditoriaSistema::getHashIntegridad);
    }

    private void configurarColumnasErrores() {
        var c = tvErrores.getColumns();
        if (c.size() < 4) {
            return;
        }
        AuditoriaViewController.<ErrorSistema>setTexto(c.get(0), ErrorSistema::getCodigoError);
        AuditoriaViewController.<ErrorSistema>setTexto(c.get(1), ErrorSistema::getModulo);
        AuditoriaViewController.<ErrorSistema>setTexto(c.get(2), ErrorSistema::getMensajeError);
        AuditoriaViewController.<ErrorSistema>setTexto(c.get(3),
                e -> e.getCreadoEn() == null ? "" : FORMATO.format(e.getCreadoEn()));
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static <T> void setTexto(TableColumn columna, java.util.function.Function<T, String> extractor) {
        columna.setCellValueFactory(d -> new SimpleStringProperty(extractor.apply(
                (T) ((TableColumn.CellDataFeatures) d).getValue())));
    }

    private void cargar(String filtro) {
        try {
            tvAuditoria.getItems().setAll(consulta.auditoriaReciente(filtro));
            tvErrores.getItems().setAll(consulta.erroresRecientes());
        } catch (Exception e) {
            Alertas.error(e);
        }
    }

    @FXML
    private void handleFiltrar() {
        cargar(txtBuscarAuditoria.getText());
    }
}
