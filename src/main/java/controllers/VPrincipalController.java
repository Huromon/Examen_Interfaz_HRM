package controllers;

import common.AppContext;
import common.SceneNavegator;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.util.StringConverter;
import models.Mascota;
import models.Resumen;
import models.Visita;

import java.math.BigDecimal;
import java.net.URL;
import java.sql.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.ResourceBundle;

public class VPrincipalController implements Initializable {

    @FXML
    private BorderPane fondo;
    @FXML
    private ChoiceBox<String> choboxEspecies;
    @FXML
    private TableColumn<Resumen, BigDecimal> cTotal;
    @FXML
    private Button btnEliminar;
    @FXML
    private Button btnFiltrar;
    @FXML
    private TextField filtroNombre;
    @FXML
    private Label txtTotalFacturado;
    @FXML
    private TableColumn<Resumen, String> cEspecies;
    @FXML
    private Button btnAñadir;
    @FXML
    private TableView<Resumen> tableResumen;
    @FXML
    private ListView<Mascota> listaMascota;
    private Boolean filt;
    private List<Mascota> mascotaList;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        filt=false;

      mascotaList = (List<Mascota>) AppContext.getInstance().get("mascotas");

        listaMascota.getItems().clear();
        if (mascotaList != null) {
            listaMascota.getItems().addAll(mascotaList);
        }

        listaMascota.setCellFactory(lista -> new ListCell<>() {
            @Override
            protected void updateItem(Mascota mascota, boolean empty) {
                super.updateItem(mascota, empty);
                if (empty || mascota == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    Label etiqueta = new Label(formatearMascota(mascota));
                    etiqueta.setWrapText(true);
                    setText(null);
                    setGraphic(etiqueta);
                }
            }
        });

        listaMascota.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                Mascota seleccionada = listaMascota.getSelectionModel().getSelectedItem();
                if (seleccionada != null) {
                    AppContext.getInstance().put("mascotaSeleccionada", seleccionada);
                    SceneNavegator.navigateToInjection(
                            "mascota-view.fxml",
                            "Mascota: " + seleccionada.getNombre());
                }
            }
        });

        Map<String, BigDecimal> importesPorEspecie = new HashMap<>();
        if (mascotaList != null) {
            for (Mascota mascota : mascotaList) {
                if (mascota.getVisitas() == null) {
                    continue;
                }
                for (Visita visita : mascota.getVisitas()) {
                    BigDecimal importe = visita.getImporte() != null ? visita.getImporte() : BigDecimal.ZERO;
                    importesPorEspecie.merge(mascota.getEspecie(), importe, BigDecimal::add);
                }
            }
        }

        cEspecies.setCellValueFactory(datos -> new SimpleStringProperty(datos.getValue().getEspecie()));
        cTotal.setCellValueFactory(datos -> new SimpleObjectProperty<>(datos.getValue().getImporte()));

        tableResumen.setItems(FXCollections.observableArrayList());
        for (Map.Entry<String, BigDecimal> entry : importesPorEspecie.entrySet()) {
            tableResumen.getItems().add(new Resumen(entry.getKey(), entry.getValue()));
        }

        choboxEspecies.setConverter(new StringConverter<>() {
            @Override
            public String toString(String especie) {
                return especie == null ? "(Todas)" : especie;
            }

            @Override
            public String fromString(String texto) {
                return "(Todas)".equals(texto) ? null : texto;
            }
        });
        choboxEspecies.getItems().clear();
        choboxEspecies.getItems().add(null);
        choboxEspecies.getItems().addAll(importesPorEspecie.keySet());
        choboxEspecies.setValue(null);

        BigDecimal totalFacturado = importesPorEspecie.values()
                .stream()
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        txtTotalFacturado.setText("Total Facturado: " + totalFacturado);
    }

    @FXML
    public void onEliminar(ActionEvent actionEvent) {
        Mascota mascota = listaMascota.getSelectionModel().getSelectedItem();
        if (mascota == null) {
            Object seleccionado = AppContext.getInstance().get("mascotaSeleccionada");
            mascota = seleccionado instanceof Mascota ? (Mascota) seleccionado : null;
        }
        if (mascota == null) {
            new Alert(Alert.AlertType.INFORMATION,
                    "Selecciona una mascota para eliminar.", ButtonType.OK).showAndWait();
            return;
        }

        int indice = listaMascota.getItems().indexOf(mascota);

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Eliminar la mascota?");
        confirmacion.setContentText("Se eliminará " + mascota.getNombre()
                + " (" + mascota.getEspecie() + ").");
        ButtonType confirmar = new ButtonType("Eliminar", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelar = new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);
        confirmacion.getButtonTypes().setAll(confirmar, cancelar);

        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        boolean eliminado = respuesta.isPresent() && respuesta.get() == confirmar;

        if (eliminado) {
            if (mascotaList != null) {
                mascotaList.remove(mascota);
                AppContext.getInstance().put("mascotas", mascotaList);
            }
            listaMascota.getItems().remove(mascota);

            if (listaMascota.getItems().isEmpty()) {
                AppContext.getInstance().getDatos().remove("mascotaSeleccionada");
            } else {
                int nuevoIndice = Math.min(Math.max(indice, 0), listaMascota.getItems().size() - 1);
                Mascota siguiente = listaMascota.getItems().get(nuevoIndice);
                listaMascota.getSelectionModel().select(nuevoIndice);
                AppContext.getInstance().put("mascotaSeleccionada", siguiente);
            }
        } else {
            listaMascota.getSelectionModel().select(mascota);
            AppContext.getInstance().put("mascotaSeleccionada", mascota);
        }
    }

    @FXML
    public void onAñadir(ActionEvent actionEvent) {
        SceneNavegator.navigateToInjection("alta-view.fxml", "Alta de mascota");
    }

    @FXML
    public void onFiltrear(ActionEvent actionEvent) {
        String nombre = filtroNombre.getText() == null || filtroNombre.getText().isBlank()
                ? null : filtroNombre.getText().trim();
        String especie = choboxEspecies.getValue();

        if (filt || (nombre == null && especie == null)) {
            quitarFiltro();
            return;
        }

        listaMascota.getItems().clear();
        if (mascotaList != null) {
            for (Mascota mascota : mascotaList) {
                if (nombre != null && (mascota.getNombre() == null
                        || !mascota.getNombre().toLowerCase().contains(nombre.toLowerCase()))) {
                    continue;
                }
                if (especie != null && !especie.equals(mascota.getEspecie())) {
                    continue;
                }
                listaMascota.getItems().add(mascota);
            }
        }
        btnFiltrar.setText("QuitarFiltro");
        filt = true;
    }

    private String formatearMascota(Mascota mascota) {
        return valor(mascota.getNombre())
                + " | " + valor(mascota.getEspecie()) + "\n"
                + "Nacimiento: " + fecha(mascota.getFecha_nacimiento())
                + " | Última visita: " + fecha(ultimaVisita(mascota)) + "\n"
                + "Dueño: " + valor(mascota.getNombre_dueno())
                + " | Teléfono: " + valor(mascota.getTelefono_dueno());
    }

    private String valor(String texto) {
        return texto == null || texto.isBlank() ? "-" : texto;
    }

    private String fecha(Date fecha) {
        return fecha == null ? "-" : fecha.toString();
    }

    private Date ultimaVisita(Mascota mascota) {
        if (mascota.getUltima_visita() != null) {
            return mascota.getUltima_visita();
        }
        if (mascota.getVisitas() == null) {
            return null;
        }
        Date ultima = null;
        for (Visita visita : mascota.getVisitas()) {
            if (visita != null && visita.getFecha() != null
                    && (ultima == null || visita.getFecha().after(ultima))) {
                ultima = visita.getFecha();
            }
        }
        return ultima;
    }

    private void quitarFiltro() {
        filt = false;
        filtroNombre.clear();
        choboxEspecies.setValue(null);
        listaMascota.getItems().clear();
        if (mascotaList != null) {
            listaMascota.getItems().addAll(mascotaList);
        }
        btnFiltrar.setText("Filtrar");
    }
}
