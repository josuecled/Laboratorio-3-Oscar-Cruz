/** Conserva el resultado de una asignacion aunque la orden se reprograme despues. */
public class Visita {
    private final OrdenServicio orden;
    private ResultadoVisita resultado;

    Visita(OrdenServicio orden) {
        if (orden == null) {
            throw new IllegalArgumentException("La orden de la visita es obligatoria.");
        }
        this.orden = orden;
        this.resultado = ResultadoVisita.SIN_REGISTRAR;
    }

    public OrdenServicio getOrden() {
        return orden;
    }

    public ResultadoVisita getResultado() {
        return resultado;
    }

    void registrarResultado(ResultadoVisita nuevoResultado) {
        if (resultado != ResultadoVisita.SIN_REGISTRAR) {
            throw new IllegalStateException("Esta visita ya tiene un resultado registrado.");
        }
        if (nuevoResultado == null || nuevoResultado == ResultadoVisita.SIN_REGISTRAR) {
            throw new IllegalArgumentException("El resultado debe ser completada o fallida.");
        }
        orden.registrarResultado(nuevoResultado);
        resultado = nuevoResultado;
    }

    @Override
    public String toString() {
        return "Orden: " + orden.getCodigo() + " | Resultado de esta jornada: " + resultado;
    }
}
