package models;

import lombok.*;

import java.math.BigDecimal;
import java.sql.Date;

@Data
@Getter
@Setter
@NoArgsConstructor
public class Visita {

    private int id;

    private Date fecha;

    private String motivo;

    private BigDecimal importe;

    private int mascotaid;


}
