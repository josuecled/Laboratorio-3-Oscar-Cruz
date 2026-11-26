import java.math.BigDecimal;

/** Estado comun de las ordenes y contrato polimorfico de las categorias. */
public abstract class OrdenServicio {
    private final String codigo;
    private final String cliente;
    private final String direccion;
    private final BigDecimal horasEstimadas;
    private final Zona zona;
    private EstadoOrden estado;
    private int visitasRealizadas;
    private BigDecimal ingresoRegistro;

    protected OrdenServicio(String codigo, String cliente, String direccion,
                            BigDecimal horasEstimadas, Zona zona) {
        if (codigo == null || codigo.trim().isEmpty()
                || cliente == null || cliente.trim().isEmpty()
                || direccion == null || direccion.trim().isEmpty()) {
            throw new IllegalArgumentException("Codigo, cliente y direccion son obligatorios.");
        }
        if (horasEstimadas == null || horasEstimadas.signum() <= 0) {
            throw new IllegalArgumentException("Las horas estimadas deben ser mayores que cero.");
        }
        if (zona == null) {
            throw new IllegalArgumentException("Debe seleccionar una zona valida.");
        }
        this.codigo = codigo.trim();
        this.cliente = cliente.trim();
        this.direccion = direccion.trim();
        this.horasEstimadas = horasEstimadas;
        this.zona = zona;
        this.estado = EstadoOrden.PENDIENTE;
        this.visitasRealizadas = 0;
        this.ingresoRegistro = new BigDecimal("0.00");
    }

    public abstract String getCategoria();

    public abstract BigDecimal calcularCosto();

    public abstract int diasAtencion();

    public int maximoVisitas() {
        return 3;
    }

    public boolean compatibleCon(Cuadrilla cuadrilla) {
        return cuadrilla != null;
    }

    public String getCodigo() {
        return codigo;
    }

    public BigDecimal getHorasEstimadas() {
        return horasEstimadas;
    }

    protected Zona getZona() {
        return zona;
    }

    public EstadoOrden getEstado() {
        return estado;
    }

    public int getVisitasRealizadas() {
        return visitasRealizadas;
    }

    public BigDecimal getIngresoRegistro() {
        return ingresoRegistro;
    }

    /** El contador solo aumenta al iniciar una jornada, nunca al asignar. */
    public BigDecimal getIngresoVisitas() {
        return new BigDecimal("40.00")
                .multiply(BigDecimal.valueOf(Math.max(0, visitasRealizadas - 1)));
    }

    public BigDecimal getIngresoTotal() {
        return ingresoRegistro.add(getIngresoVisitas());
    }

    protected BigDecimal tarifaBase() {
        return getZona() == Zona.METROPOLITANA
                ? new BigDecimal("100.00") : new BigDecimal("175.00");
    }

    protected String detalleEspecifico() {
        return "";
    }

    /** Acceso de paquete: el sistema confirma el registro despues de validar unicidad. */
    void cobrarRegistro() {
        exigirEstado(EstadoOrden.PENDIENTE);
        if (visitasRealizadas != 0 || ingresoRegistro.signum() != 0) {
            throw new IllegalStateException("La orden ya tiene cobros o visitas registrados.");
        }
        BigDecimal costo = calcularCosto();
        if (costo == null || costo.signum() <= 0) {
            throw new IllegalArgumentException("El costo de la categoria debe ser positivo.");
        }
        ingresoRegistro = costo;
    }

    void asignar() {
        exigirEstado(EstadoOrden.PENDIENTE);
        if (visitasRealizadas >= maximoVisitas()) {
            throw new IllegalStateException("La orden ya agoto sus visitas.");
        }
        estado = EstadoOrden.ASIGNADA;
    }

    void retirarAsignacion() {
        exigirEstado(EstadoOrden.ASIGNADA);
        estado = EstadoOrden.PENDIENTE;
    }

    /** Permite comprobar todas las ordenes antes de iniciar cualquiera de ellas. */
    void validarInicioVisita() {
        exigirEstado(EstadoOrden.ASIGNADA);
        if (visitasRealizadas >= maximoVisitas()) {
            throw new IllegalStateException("La orden ya agoto sus visitas.");
        }
    }

    void iniciarVisita() {
        validarInicioVisita();
        visitasRealizadas++;
        estado = EstadoOrden.EN_ATENCION;
    }

    void registrarResultado(ResultadoVisita resultado) {
        exigirEstado(EstadoOrden.EN_ATENCION);
        if (resultado == null || resultado == ResultadoVisita.SIN_REGISTRAR) {
            throw new IllegalArgumentException("El resultado debe ser completada o fallida.");
        }
        if (resultado == ResultadoVisita.COMPLETADA) {
            estado = EstadoOrden.COMPLETADA;
        } else {
            estado = visitasRealizadas >= maximoVisitas()
                    ? EstadoOrden.CANCELADA : EstadoOrden.PENDIENTE;
        }
    }

    private void exigirEstado(EstadoOrden esperado) {
        if (estado != esperado) {
            throw new IllegalStateException("La orden " + codigo + " esta " + estado
                    + "; esta operacion requiere " + esperado + ".");
        }
    }

    @Override
    public String toString() {
        String detalle = detalleEspecifico();
        return "Codigo: " + codigo + " | Categoria: " + getCategoria()
                + " | Cliente: " + cliente + " | Direccion: " + direccion
                + " | Horas estimadas: " + horasEstimadas.toPlainString()
                + " | Zona: " + zona + " | Estado: " + estado
                + " | Visitas: " + visitasRealizadas + "/" + maximoVisitas()
                + " | Costo: Q" + calcularCosto().toPlainString()
                + " | Atencion: " + diasAtencion() + " dias habiles"
                + (detalle.isEmpty() ? "" : " | " + detalle);
    }
}
