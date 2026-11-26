import java.math.BigDecimal;
import java.math.RoundingMode;

public class MantenimientoAire extends OrdenServicio {
    private final int capacidadBtu;

    public MantenimientoAire(String codigo, String cliente, String direccion,
                             BigDecimal horasEstimadas, Zona zona, int capacidadBtu) {
        super(codigo, cliente, direccion, horasEstimadas, zona);
        if (zona != Zona.METROPOLITANA) {
            throw new IllegalArgumentException("El mantenimiento de aire solo se admite en zona metropolitana.");
        }
        if (capacidadBtu < 9000 || capacidadBtu > 60000) {
            throw new IllegalArgumentException("La capacidad debe estar entre 9000 y 60000 BTU.");
        }
        this.capacidadBtu = capacidadBtu;
    }

    @Override
    public String getCategoria() {
        return "Mantenimiento de aire acondicionado";
    }

    @Override
    public BigDecimal calcularCosto() {
        return tarifaBase().add(getHorasEstimadas().multiply(new BigDecimal("110.00")))
                .add(new BigDecimal("80.00")).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public int diasAtencion() {
        return 2;
    }

    @Override
    public int maximoVisitas() {
        return 1;
    }

    @Override
    public boolean compatibleCon(Cuadrilla cuadrilla) {
        return super.compatibleCon(cuadrilla) && cuadrilla.isCertificadaRefrigeracion();
    }

    @Override
    protected String detalleEspecifico() {
        return "Capacidad: " + capacidadBtu + " BTU";
    }
}
