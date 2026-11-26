import java.math.BigDecimal;

public class Diagnostico extends OrdenServicio {
    public Diagnostico(String codigo, String cliente, String direccion,
                       BigDecimal horasEstimadas, Zona zona) {
        super(codigo, cliente, direccion, horasEstimadas, zona);
        if (horasEstimadas.compareTo(new BigDecimal("1.5")) > 0) {
            throw new IllegalArgumentException("Un diagnostico no puede superar 1.5 horas.");
        }
    }

    @Override
    public String getCategoria() {
        return "Diagnostico";
    }

    @Override
    public BigDecimal calcularCosto() {
        return getZona() == Zona.METROPOLITANA
                ? new BigDecimal("150.00") : new BigDecimal("225.00");
    }

    @Override
    public int diasAtencion() {
        return getZona() == Zona.METROPOLITANA ? 1 : 2;
    }

}
