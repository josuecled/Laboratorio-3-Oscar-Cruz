import java.math.BigDecimal;
import java.util.ArrayList;

/** Controla las asignaciones y visitas de una cuadrilla durante una jornada. */
public class Jornada {
    private final String codigo;
    private final Cuadrilla cuadrilla;
    private final ArrayList<Visita> visitas;
    private EstadoJornada estado;

    Jornada(String codigo, Cuadrilla cuadrilla) {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new IllegalArgumentException("El codigo de la jornada es obligatorio.");
        }
        if (cuadrilla == null) {
            throw new IllegalArgumentException("La cuadrilla de la jornada es obligatoria.");
        }
        this.codigo = codigo.trim();
        this.cuadrilla = cuadrilla;
        this.visitas = new ArrayList<Visita>();
        this.estado = EstadoJornada.PREPARACION;
    }

    public String getCodigo() {
        return codigo;
    }

    public Cuadrilla getCuadrilla() {
        return cuadrilla;
    }

    public EstadoJornada getEstado() {
        return estado;
    }

    public BigDecimal getHorasAsignadas() {
        BigDecimal horas = BigDecimal.ZERO;
        for (Visita visita : visitas) {
            horas = horas.add(visita.getOrden().getHorasEstimadas());
        }
        return horas;
    }

    public BigDecimal getCapacidadDisponible() {
        return cuadrilla.getCapacidadHoras().subtract(getHorasAsignadas());
    }

    public void asignarOrden(OrdenServicio orden) {
        exigirPreparacion();
        if (orden == null) {
            throw new IllegalArgumentException("La orden es obligatoria.");
        }
        if (orden.getEstado() != EstadoOrden.PENDIENTE) {
            throw new IllegalStateException("Solo se pueden asignar ordenes pendientes.");
        }
        if (getHorasAsignadas().add(orden.getHorasEstimadas())
                .compareTo(cuadrilla.getCapacidadHoras()) > 0) {
            throw new IllegalArgumentException("La asignacion supera la capacidad de la cuadrilla.");
        }
        if (!orden.compatibleCon(cuadrilla)) {
            throw new IllegalArgumentException("La orden no es compatible con la cuadrilla seleccionada.");
        }
        Visita visita = new Visita(orden);
        orden.asignar();
        visitas.add(visita);
    }

    public void retirarOrden(String codigoOrden) {
        exigirPreparacion();
        Visita visita = buscarVisita(codigoOrden);
        visita.getOrden().retirarAsignacion();
        visitas.remove(visita);
    }

    public void iniciar() {
        exigirPreparacion();
        if (visitas.isEmpty()) {
            throw new IllegalStateException("No se puede iniciar una jornada vacia.");
        }
        // Primero se valida el conjunto; despues se aplican todos los cambios.
        for (Visita visita : visitas) {
            visita.getOrden().validarInicioVisita();
        }
        for (Visita visita : visitas) {
            visita.getOrden().iniciarVisita();
        }
        estado = EstadoJornada.INICIADA;
    }

    public void registrarResultado(String codigoOrden, ResultadoVisita resultado) {
        if (estado != EstadoJornada.INICIADA) {
            throw new IllegalStateException("Los resultados solo se registran en una jornada iniciada.");
        }
        Visita visita = buscarVisita(codigoOrden);
        visita.registrarResultado(resultado);
        boolean todosRegistrados = true;
        for (Visita actual : visitas) {
            if (actual.getResultado() == ResultadoVisita.SIN_REGISTRAR) {
                todosRegistrados = false;
                break;
            }
        }
        if (todosRegistrados) {
            estado = EstadoJornada.CERRADA;
        }
    }

    private void exigirPreparacion() {
        if (estado != EstadoJornada.PREPARACION) {
            throw new IllegalStateException("Esta operacion requiere una jornada en preparacion.");
        }
    }

    private Visita buscarVisita(String codigoOrden) {
        if (codigoOrden == null || codigoOrden.trim().isEmpty()) {
            throw new IllegalArgumentException("El codigo de la orden es obligatorio.");
        }
        for (Visita visita : visitas) {
            if (visita.getOrden().getCodigo().equalsIgnoreCase(codigoOrden.trim())) {
                return visita;
            }
        }
        throw new IllegalArgumentException("La orden no pertenece a esta jornada.");
    }

    @Override
    public String toString() {
        String salto = System.lineSeparator();
        StringBuilder texto = new StringBuilder("Jornada: ").append(codigo)
                .append(" | Estado: ").append(estado).append(" | Cuadrilla: ")
                .append(cuadrilla.getCodigo()).append(" | Horas asignadas: ")
                .append(getHorasAsignadas().toPlainString()).append(" | Capacidad disponible: ")
                .append(getCapacidadDisponible().toPlainString()).append(" horas");
        for (Visita visita : visitas) {
            texto.append(salto).append("  ").append(visita);
        }
        return texto.toString();
    }
}
