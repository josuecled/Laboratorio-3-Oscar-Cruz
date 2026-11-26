import java.math.BigDecimal;
import java.math.RoundingMode;

public class Instalacion extends OrdenServicio {
    private final int puntos;

    public Instalacion(String codigo, String cliente, String direccion,
                       BigDecimal horasEstimadas, Zona zona, int puntos) {
        super(codigo, cliente, direccion, horasEstimadas, zona);
        if (puntos <= 0) {
            throw new IllegalArgumentException("La cantidad de puntos debe ser un entero positivo.");
        }
        this.puntos = puntos;
    }

    @Override
    public String getCategoria() {
        return "Instalacion";
    }

    @Override
    public BigDecimal calcularCosto() {
        BigDecimal horasPorPuntos = BigDecimal.valueOf(puntos).multiply(new BigDecimal("0.75"));
        BigDecimal horasCobradas = getHorasEstimadas().max(horasPorPuntos)
                .setScale(0, RoundingMode.CEILING);
        return tarifaBase().add(horasCobradas.multiply(new BigDecimal("90.00")));
    }

    @Override
    public int diasAtencion() {
        return getZona() == Zona.METROPOLITANA ? 3 : 5;
    }

    @Override
    protected String detalleEspecifico() {
        return "Puntos: " + puntos;
    }
}
