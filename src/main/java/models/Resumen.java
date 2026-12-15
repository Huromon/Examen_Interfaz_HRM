package models;

import java.math.BigDecimal;

public class Resumen {
    private String especie;
    private BigDecimal importe;

    public Resumen(String especie, BigDecimal importe) {
        this.especie = especie;
        this.importe = importe;
    }

    public String getEspecie() {
        return especie;
    }

    public BigDecimal getImporte() {
        return importe;    }
}
