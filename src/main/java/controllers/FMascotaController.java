package controllers;

import common.AppContext;
import common.SceneNavegator;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import models.Mascota;
import models.Visita;

import java.math.BigDecimal;
import java.net.URL;
import java.sql.Date;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

public class FMascotaController implements Initializable {

    @FXML
    private Label lblNombre;
    @FXML
    private Label lblEspecie;
    @FXML
    private Label lblDueno;
    @FXML
    private Label lblTelefono;
    @FXML
    private ListView<Visita> listaVisitas;
    @FXML
    private TextField txtMotivoVisita;
    @FXML
    private TextField txtImporteVisita;
    @FXML
    private Label lblMensaje;

    private Mascota mascota;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        mascota = (Mascota) AppContext.getInstance().get("mascotaSeleccionada");
        if (mascota == null) {
            lblMensaje.setText("No hay ninguna mascota seleccionada.");
            return;
        }
        if (mascota.getVisitas() == null) {
            mascota.setVisitas(new ArrayList<>());
        }

        lblMensaje.setText("");
        lblNombre.setText(mascota.getNombre());
        lblEspecie.setText(mascota.getEspecie());
        lblDueno.setText(mascota.getNombre_dueno());
        lblTelefono.setText(mascota.getTelefono_dueno());

        listaVisitas.setItems(FXCollections.observableList(mascota.getVisitas()));
        listaVisitas.setCellFactory(lista -> new ListCell<>() {
            @Override
            protected void updateItem(Visita visita, boolean empty) {
                super.updateItem(visita, empty);
                if (empty || visita == null) {
                    setText(null);
                } else {
                    setText((visita.getMotivo() == null ? "Visita" : visita.getMotivo())
                            + " | " + visita.getFecha()
                            + " | " + (visita.getImporte() != null
                                    ? visita.getImporte().toPlainString() : "0.00"));
                }
            }
        });
    }

    @FXML
    public void onAnadirVisita(ActionEvent actionEvent) {
        if (mascota == null) {
            return;
        }

        String motivo = txtMotivoVisita.getText() == null ? "" : txtMotivoVisita.getText().trim();
        if (motivo.isEmpty()) {
            lblMensaje.setText("El motivo de la visita es obligatorio.");
            return;
        }

        BigDecimal importe = BigDecimal.ZERO;
        String textoImporte = txtImporteVisita.getText();
        if (textoImporte != null && !textoImporte.isBlank()) {
            try {
                importe = new BigDecimal(textoImporte.trim().replace(',', '.'));
            } catch (NumberFormatException e) {
                lblMensaje.setText("El importe debe ser un número.");
                return;
            }
        }

        Visita visita = new Visita();
        visita.setId(nuevoIdVisita());
        visita.setMascotaid(mascota.getId());
        visita.setFecha(Date.valueOf(LocalDate.now()));
        visita.setMotivo(motivo);
        visita.setImporte(importe);

        mascota.getVisitas().add(visita);
        mascota.setUltima_visita(visita.getFecha());

        txtMotivoVisita.clear();
        txtImporteVisita.clear();
        lblMensaje.setText("");
    }

    @FXML
    public void onQuitarVisita(ActionEvent actionEvent) {
        if (mascota == null) {
            return;
        }
        Visita seleccionada = listaVisitas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            lblMensaje.setText("Selecciona una visita para quitar.");
            return;
        }
        mascota.getVisitas().remove(seleccionada);
        lblMensaje.setText("");
    }

    private int nuevoIdVisita() {
        int max = 0;
        Object datos = AppContext.getInstance().get("mascotas");
        if (datos instanceof List<?>) {
            for (Object item : (List<?>) datos) {
                if (item instanceof Mascota) {
                    Mascota otra = (Mascota) item;
                    if (otra.getVisitas() != null) {
                        for (Visita visita : otra.getVisitas()) {
                            if (visita.getId() > max) {
                                max = visita.getId();
                            }
                        }
                    }
                }
            }
        }
        return max + 1;
    }

    @FXML
    public void onVolver(ActionEvent actionEvent) {
        SceneNavegator.navigateToInjection("principal-view.fxml", "Principal");
    }
}
