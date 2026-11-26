import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;

/** Registro en memoria, unicidad, disponibilidad de cuadrillas y reportes. */
public class SistemaTecniHogar {
    private final ArrayList<OrdenServicio> ordenes;
    private final ArrayList<Cuadrilla> cuadrillas;
    private final ArrayList<Jornada> jornadas;

    public SistemaTecniHogar() {
        ordenes = new ArrayList<OrdenServicio>();
        cuadrillas = new ArrayList<Cuadrilla>();
        jornadas = new ArrayList<Jornada>();
        cargarDatosIniciales();
    }

    public String cotizar(OrdenServicio orden) {
        if (orden == null) {
            throw new IllegalArgumentException("La orden a cotizar es obligatoria.");
        }
        return "Cotizacion de " + orden.getCategoria() + ": Q"
                + orden.calcularCosto().toPlainString() + " | Atencion estimada: "
                + orden.diasAtencion() + " dias habiles. No se ha registrado ni cobrado.";
    }

    public void registrarOrden(OrdenServicio orden) {
        if (orden == null) {
            throw new IllegalArgumentException("La orden es obligatoria.");
        }
        for (OrdenServicio actual : ordenes) {
            if (actual.getCodigo().equalsIgnoreCase(orden.getCodigo())) {
                throw new IllegalArgumentException("Ya existe una orden con ese codigo.");
            }
        }
        orden.cobrarRegistro();
        ordenes.add(orden);
    }

    public void registrarCuadrilla(Cuadrilla cuadrilla) {
        if (cuadrilla == null) {
            throw new IllegalArgumentException("La cuadrilla es obligatoria.");
        }
        for (Cuadrilla actual : cuadrillas) {
            if (actual.getCodigo().equalsIgnoreCase(cuadrilla.getCodigo())) {
                throw new IllegalArgumentException("Ya existe una cuadrilla con ese codigo.");
            }
        }
        cuadrillas.add(cuadrilla);
    }

    public Jornada crearJornada(String codigo, String codigoCuadrilla) {
        String codigoNuevo = validarCodigo(codigo);
        for (Jornada actual : jornadas) {
            if (actual.getCodigo().equalsIgnoreCase(codigoNuevo)) {
                throw new IllegalArgumentException("Ya existe una jornada con ese codigo.");
            }
        }
        Cuadrilla cuadrilla = buscarCuadrilla(codigoCuadrilla);
        for (Jornada actual : jornadas) {
            if (actual.getCuadrilla() == cuadrilla && actual.getEstado() != EstadoJornada.CERRADA) {
                throw new IllegalStateException("La cuadrilla ya tiene una jornada sin cerrar.");
            }
        }
        Jornada nueva = new Jornada(codigoNuevo, cuadrilla);
        jornadas.add(nueva);
        return nueva;
    }

    public OrdenServicio buscarOrden(String codigo) {
        String buscado = validarCodigo(codigo);
        for (OrdenServicio orden : ordenes) {
            if (orden.getCodigo().equalsIgnoreCase(buscado)) {
                return orden;
            }
        }
        throw new IllegalArgumentException("No existe una orden con el codigo indicado.");
    }

    public Cuadrilla buscarCuadrilla(String codigo) {
        String buscado = validarCodigo(codigo);
        for (Cuadrilla cuadrilla : cuadrillas) {
            if (cuadrilla.getCodigo().equalsIgnoreCase(buscado)) {
                return cuadrilla;
            }
        }
        throw new IllegalArgumentException("No existe una cuadrilla con el codigo indicado.");
    }

    public Jornada buscarJornada(String codigo) {
        String buscado = validarCodigo(codigo);
        for (Jornada jornada : jornadas) {
            if (jornada.getCodigo().equalsIgnoreCase(buscado)) {
                return jornada;
            }
        }
        throw new IllegalArgumentException("No existe una jornada con el codigo indicado.");
    }

    public String consultarOrdenes() {
        StringBuilder texto = new StringBuilder();
        for (OrdenServicio orden : ordenes) {
            texto.append(orden).append(System.lineSeparator());
        }
        return texto.length() == 0 ? "No hay ordenes registradas." : texto.toString();
    }

    public String consultarCuadrillas() {
        StringBuilder texto = new StringBuilder();
        for (Cuadrilla cuadrilla : cuadrillas) {
            texto.append(cuadrilla).append(System.lineSeparator());
        }
        return texto.length() == 0 ? "No hay cuadrillas registradas." : texto.toString();
    }

    public String reporteOrdenes() {
        String salto = System.lineSeparator();
        StringBuilder texto = new StringBuilder("ORDENES POR CATEGORIA Y ESTADO").append(salto);
        LinkedHashMap<String, ArrayList<OrdenServicio>> grupos = agruparOrdenes();
        for (String categoria : grupos.keySet()) {
            ArrayList<OrdenServicio> grupo = grupos.get(categoria);
            texto.append(categoria).append(" | Total: ").append(grupo.size());
            for (EstadoOrden estado : EstadoOrden.values()) {
                int cantidad = 0;
                for (OrdenServicio orden : grupo) {
                    if (orden.getEstado() == estado) {
                        cantidad++;
                    }
                }
                texto.append(" | ").append(estado).append(": ").append(cantidad);
            }
            texto.append(salto);
        }
        texto.append("TOTAL DE ORDENES: ").append(ordenes.size()).append(salto);
        texto.append("TOTALES POR ESTADO").append(salto);
        for (EstadoOrden estado : EstadoOrden.values()) {
            int cantidad = 0;
            for (OrdenServicio orden : ordenes) {
                if (orden.getEstado() == estado) {
                    cantidad++;
                }
            }
            texto.append(estado).append(": ").append(cantidad).append(salto);
        }
        return texto.toString();
    }

    public String reporteIngresos() {
        BigDecimal registro = new BigDecimal("0.00");
        BigDecimal adicionales = new BigDecimal("0.00");
        for (OrdenServicio orden : ordenes) {
            registro = registro.add(orden.getIngresoRegistro());
            adicionales = adicionales.add(orden.getIngresoVisitas());
        }
        String salto = System.lineSeparator();
        StringBuilder texto = new StringBuilder("REPORTE DE INGRESOS").append(salto);
        texto.append("Ingresos por registro: Q").append(registro.toPlainString()).append(salto);
        texto.append("Ingresos por visitas adicionales: Q").append(adicionales.toPlainString()).append(salto);
        texto.append("Ingreso total: Q").append(registro.add(adicionales).toPlainString()).append(salto);
        texto.append("INGRESO POR CATEGORIA").append(salto);
        LinkedHashMap<String, ArrayList<OrdenServicio>> grupos = agruparOrdenes();
        for (String categoria : grupos.keySet()) {
            BigDecimal ingreso = new BigDecimal("0.00");
            for (OrdenServicio orden : grupos.get(categoria)) {
                ingreso = ingreso.add(orden.getIngresoTotal());
            }
            texto.append(categoria).append(": Q").append(ingreso.toPlainString()).append(salto);
        }
        return texto.toString();
    }

    public String reporteJornadasAbiertas() {
        StringBuilder texto = new StringBuilder();
        for (Jornada jornada : jornadas) {
            if (jornada.getEstado() != EstadoJornada.CERRADA) {
                texto.append(jornada).append(System.lineSeparator());
            }
        }
        return texto.length() == 0 ? "No hay jornadas abiertas." : texto.toString();
    }

    private String validarCodigo(String codigo) {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new IllegalArgumentException("El codigo es obligatorio.");
        }
        return codigo.trim();
    }

    private LinkedHashMap<String, ArrayList<OrdenServicio>> agruparOrdenes() {
        LinkedHashMap<String, ArrayList<OrdenServicio>> grupos =
                new LinkedHashMap<String, ArrayList<OrdenServicio>>();
        for (OrdenServicio orden : ordenes) {
            String categoria = orden.getCategoria();
            if (!grupos.containsKey(categoria)) {
                grupos.put(categoria, new ArrayList<OrdenServicio>());
            }
            grupos.get(categoria).add(orden);
        }
        return grupos;
    }

    private void cargarDatosIniciales() {
        // La carga inicial exigida por la guia no representa registros cobrados.
        ordenes.add(new Diagnostico("D01", "Ana Lopez", "Zona 1",
                new BigDecimal("1.0"), Zona.METROPOLITANA));
        ordenes.add(new Diagnostico("D02", "Luis Perez", "Villa Canales",
                new BigDecimal("1.5"), Zona.PERIFERICA));
        ordenes.add(new Instalacion("I01", "Marta Diaz", "Zona 10",
                new BigDecimal("2.5"), Zona.METROPOLITANA, 5));
        ordenes.add(new Instalacion("I02", "Carlos Ruiz", "Amatitlan",
                new BigDecimal("1.2"), Zona.PERIFERICA, 1));
        ordenes.add(new InstalacionElectricaCertificada("E01", "Sofia Morales", "Zona 11",
                new BigDecimal("2.5"), Zona.METROPOLITANA, 5, new BigDecimal("2000")));
        ordenes.add(new InstalacionElectricaCertificada("E02", "Diego Reyes", "Palencia",
                new BigDecimal("3"), Zona.PERIFERICA, 2, new BigDecimal("3500")));
        ordenes.add(new MantenimientoAire("M01", "Elena Cruz", "Zona 14",
                new BigDecimal("2"), Zona.METROPOLITANA, 12000));
        ordenes.add(new MantenimientoAire("M02", "Mario Leon", "Zona 7",
                new BigDecimal("1.5"), Zona.METROPOLITANA, 24000));
        cuadrillas.add(new Cuadrilla("C01", new BigDecimal("8"), true));
        cuadrillas.add(new Cuadrilla("C02", new BigDecimal("6"), false));
        cuadrillas.add(new Cuadrilla("C03", new BigDecimal("4"), true));
    }
}
