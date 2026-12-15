package aplicacion;

import common.AppContext;
import common.SceneNavegator;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import models.Mascota;
import models.Visita;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class App  extends Application {

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) throws IOException {
        List<Mascota> mascotaList = new ArrayList<>();

        Mascota m1 = new Mascota();
        m1.setNombre("carl");
        m1.setEspecie("perro");
        m1.setId(1);
        m1.setFecha_nacimiento(Date.valueOf(LocalDate.now()));
        m1.setNombre_dueno("Marcos");
        m1.setTelefono_dueno("123234567");
        m1.setVisitas(new ArrayList<>(List.of(
                nuevaVisita(1, 1, "Consulta", "100.00"),
                nuevaVisita(2, 1, "Vacunación", "50.00"))));
        mascotaList.add(m1);

        Mascota m2 = new Mascota();
        m2.setNombre("bob");
        m2.setEspecie("ave");
        m2.setId(2);
        m2.setFecha_nacimiento(Date.valueOf(LocalDate.now()));
        m2.setNombre_dueno("pedro");
        m2.setTelefono_dueno("87622567");
        m2.setVisitas(new ArrayList<>(List.of(
                nuevaVisita(3, 2, "Revisión", "75.50"))));
        mascotaList.add(m2);

        Mascota m3 = new Mascota();
        m3.setNombre("jeff");
        m3.setEspecie("perro");
        m3.setId(3);
        m3.setFecha_nacimiento(Date.valueOf(LocalDate.now()));
        m3.setNombre_dueno("Ana");
        m3.setTelefono_dueno("123753567");
        m3.setVisitas(new ArrayList<>(List.of(
                nuevaVisita(4, 3, "Cirugía", "200.00"))));
        mascotaList.add(m3);

        AppContext.getInstance().put("mascotas",mascotaList);

        SceneNavegator.setStage(stage);
        SceneNavegator.navigateToInjection("principal-view.fxml","Principal");
        stage.centerOnScreen();
        stage.show();
    }

    private static Visita nuevaVisita(int id, int mascotaId, String motivo, String importe) {
        Visita visita = new Visita();
        visita.setId(id);
        visita.setMascotaid(mascotaId);
        visita.setFecha(Date.valueOf(LocalDate.now()));
        visita.setMotivo(motivo);
        visita.setImporte(new BigDecimal(importe));
        return visita;
    }
}
