import java.math.BigDecimal;

/** Los datos de la cuadrilla son inmutables; su disponibilidad se deduce de las jornadas. */
public class Cuadrilla {
    private final String codigo;
    private final BigDecimal capacidadHoras;
    private final boolean certificadaRefrigeracion;

    public Cuadrilla(String codigo, BigDecimal capacidadHoras, boolean certificadaRefrigeracion) {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new IllegalArgumentException("El codigo de la cuadrilla es obligatorio.");
        }
        if (capacidadHoras == null || capacidadHoras.signum() <= 0) {
            throw new IllegalArgumentException("La capacidad de la cuadrilla debe ser mayor que cero.");
        }
        this.codigo = codigo.trim();
        this.capacidadHoras = capacidadHoras;
        this.certificadaRefrigeracion = certificadaRefrigeracion;
    }

    public String getCodigo() {
        return codigo;
    }

    public BigDecimal getCapacidadHoras() {
        return capacidadHoras;
    }

    public boolean isCertificadaRefrigeracion() {
        return certificadaRefrigeracion;
    }

    @Override
    public String toString() {
        return "Cuadrilla: " + codigo + " | Capacidad: " + capacidadHoras.toPlainString()
                + " horas | Certificacion en refrigeracion: "
                + (certificadaRefrigeracion ? "Si" : "No");
    }
}
