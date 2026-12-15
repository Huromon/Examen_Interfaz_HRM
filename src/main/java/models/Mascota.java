package models;

import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.sql.Date;
import java.util.ArrayList;
import java.util.List;
@Data
@Getter
@Setter
@NoArgsConstructor
public class Mascota {

    private int id;

    private String nombre;

    private String especie;

    private Date fecha_nacimiento;

    private String nombre_dueno;

    private String telefono_dueno;

    private Date ultima_visita;

    private List<Visita> visitas = new ArrayList<>();

}
