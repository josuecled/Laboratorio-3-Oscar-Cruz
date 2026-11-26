import java.math.BigDecimal;
import java.math.RoundingMode;

public class InstalacionElectricaCertificada extends Instalacion {
    private final BigDecimal valorMateriales;

    public InstalacionElectricaCertificada(String codigo, String cliente, String direccion,
                                          BigDecimal horasEstimadas, Zona zona, int puntos,
                                          BigDecimal valorMateriales) {
        super(codigo, cliente, direccion, horasEstimadas, zona, puntos);
        if (valorMateriales == null || valorMateriales.signum() <= 0) {
            throw new IllegalArgumentException("El valor de los materiales debe ser mayor que cero.");
        }
        this.valorMateriales = valorMateriales;
    }

    @Override
    public String getCategoria() {
        return "Instalacion electrica certificada";
    }

    @Override
    public BigDecimal calcularCosto() {
        return super.calcularCosto().add(new BigDecimal("120.00"))
                .add(valorMateriales.multiply(new BigDecimal("0.05")))
                .setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public int diasAtencion() {
        return super.diasAtencion() + 2;
    }

    @Override
    public int maximoVisitas() {
        return 2;
    }

    @Override
    protected String detalleEspecifico() {
        return super.detalleEspecifico() + " | Materiales: Q"
                + valorMateriales.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }
}
