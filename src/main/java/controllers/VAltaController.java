package controllers;

import common.AppContext;
import common.SceneNavegator;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import models.Mascota;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

public class VAltaController implements Initializable {

    @FXML
    private TextField txtNombre;
    @FXML
    private TextField txtEspecie;
    @FXML
    private TextField txtNombreDueno;
    @FXML
    private TextField txtTelefono;
    @FXML
    private Label lblMensaje;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        txtTelefono.setTextFormatter(new TextFormatter<>(change ->
                change.getControlNewText().matches("\\d{0,9}") ? change : null));
    }

    @FXML
    @SuppressWarnings("unchecked")
    public void onAnadir(ActionEvent actionEvent) {
        String nombre = txtNombre.getText() == null ? "" : txtNombre.getText().trim();
        String especie = txtEspecie.getText() == null ? "" : txtEspecie.getText().trim();
        String dueno = txtNombreDueno.getText() == null ? "" : txtNombreDueno.getText().trim();
        String telefono = txtTelefono.getText() == null ? "" : txtTelefono.getText().trim();

        if (nombre.isEmpty() || dueno.isEmpty() || especie.isEmpty()) {
            lblMensaje.setText("Nombre, especie y dueño son obligatorios.");
            return;
        }
        if (!telefono.matches("\\d{9}")) {
            lblMensaje.setText("El teléfono debe contener exactamente 9 dígitos.");
            return;
        }

        List<Mascota> mascotas = (List<Mascota>) AppContext.getInstance().get("mascotas");
        if (mascotas == null) {
            mascotas = new ArrayList<>();
        }

        int nuevoId = 1;
        for (Mascota mascota : mascotas) {
            if (mascota.getId() >= nuevoId) {
                nuevoId = mascota.getId() + 1;
            }
        }

        Mascota mascota = new Mascota();
        mascota.setId(nuevoId);
        mascota.setNombre(nombre);
        mascota.setEspecie(especie);
        mascota.setNombre_dueno(dueno);
        mascota.setTelefono_dueno(telefono);
        mascota.setVisitas(new ArrayList<>());
        mascotas.add(mascota);

        AppContext.getInstance().put("mascotas", mascotas);
        SceneNavegator.navigateToInjection("principal-view.fxml", "Principal");
    }

    @FXML
    public void onVolver(ActionEvent actionEvent) {
        SceneNavegator.navigateToInjection("principal-view.fxml", "Principal");
    }
}
