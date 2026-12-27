package com.backit.desktop.ui;

import com.backit.desktop.dto.ValidacionQrDto;
import com.backit.desktop.services.EntregaService;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.springframework.stereotype.Component;

/** Sprint 7 - devolución física verificada y valoración real (antes datos ficticios). */
@Component
public class EntregaFisicaViewController {

    @FXML private TextField txtCodigoQR;
    @FXML private Label lblObjetoInfo;
    @FXML private Label lblReclamanteInfo;
    @FXML private Button btnValidarQR;
    @FXML private Button btnConfirmarEntrega;
    @FXML private Slider sliderCalificacion;
    @FXML private TextArea txtComentarioValoracion;
    @FXML private Button btnEnviarValoracion;

    private final EntregaService entregaService;

    private ValidacionQrDto validada;

    public EntregaFisicaViewController(EntregaService entregaService) {
        this.entregaService = entregaService;
    }

    @FXML
    public void initialize() {
        btnConfirmarEntrega.setDisable(true);
        btnEnviarValoracion.setDisable(true);
    }

    @FXML
    private void handleValidarQR() {
        try {
            validada = entregaService.validar(txtCodigoQR.getText());
            lblObjetoInfo.setText("Objeto: " + validada.titulo() + " (ID " + validada.objetoId()
                    + ") · Estado: " + validada.estadoObjeto());
            lblReclamanteInfo.setText("Reclamante: " + validada.solicitante()
                    + " · Reclamación #" + validada.reclamacionId() + " (" + validada.estadoReclamacion() + ")");
            btnConfirmarEntrega.setDisable(false);
            btnEnviarValoracion.setDisable(true);
            Alertas.info("QR válido. Objeto con reclamación aprobada: se puede registrar la entrega.");
        } catch (Exception e) {
            validada = null;
            btnConfirmarEntrega.setDisable(true);
            Alertas.error(e);
        }
    }

    @FXML
    private void handleConfirmarEntrega() {
        if (validada == null) {
            Alertas.info("Valide primero el código QR.");
            return;
        }
        try {
            entregaService.confirmarEntrega(validada.objetoId());
            lblObjetoInfo.setText(lblObjetoInfo.getText() + " · ENTREGADO");
            btnConfirmarEntrega.setDisable(true);
            btnEnviarValoracion.setDisable(false);
            Alertas.info("Entrega registrada. El objeto pasó a ENTREGADO y se notificó al solicitante.");
        } catch (Exception e) {
            Alertas.error(e);
        }
    }

    @FXML
    private void handleEnviarValoracion() {
        if (validada == null) {
            Alertas.info("Registre primero la entrega.");
            return;
        }
        try {
            short calificacion = (short) Math.round(sliderCalificacion.getValue());
            entregaService.valorar(validada.reclamacionId(), calificacion, txtComentarioValoracion.getText());
            Alertas.info("Valoración registrada: " + calificacion + " estrellas.");
            btnEnviarValoracion.setDisable(true);
            txtComentarioValoracion.clear();
        } catch (Exception e) {
            Alertas.error(e);
        }
    }
}
