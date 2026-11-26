import java.math.BigDecimal;
import java.util.NoSuchElementException;
import java.util.Scanner;

/** Driver de la aplicacion de consola. */
public class Principal {
    private final Scanner scanner;
    private final SistemaTecniHogar sistema;

    private Principal() {
        scanner = new Scanner(System.in);
        sistema = new SistemaTecniHogar();
    }

    public static void main(String[] args) {
        new Principal().ejecutar();
    }

    private void ejecutar() {
        try {
            System.out.println("TECNIHOGAR - LABORATORIO 3");
            System.out.println("Datos iniciales: 8 ordenes pendientes y 3 cuadrillas; ingresos Q0.00.");
            System.out.println("Use punto para los decimales. Los datos se conservan solo en memoria.");
            int opcion = 0;
            while (opcion != 14) {
                mostrarMenu();
                try {
                    opcion = leerEntero("Opcion: ");
                    procesarOpcion(opcion);
                } catch (NumberFormatException excepcion) {
                    System.out.println("Error: ingrese un numero con el formato solicitado.");
                } catch (IllegalArgumentException | IllegalStateException excepcion) {
                    System.out.println("Error: " + excepcion.getMessage());
                }
            }
        } catch (NoSuchElementException excepcion) {
            System.out.println("Fin de la entrada. Programa finalizado.");
        } finally {
            scanner.close();
        }
    }

    private void mostrarMenu() {
        System.out.println("\n1. Cotizar orden");
        System.out.println("2. Registrar orden");
        System.out.println("3. Registrar cuadrilla");
        System.out.println("4. Crear jornada");
        System.out.println("5. Asignar orden a jornada");
        System.out.println("6. Retirar orden de jornada");
        System.out.println("7. Iniciar jornada");
        System.out.println("8. Registrar resultado de visita");
        System.out.println("9. Consultar ordenes");
        System.out.println("10. Consultar cuadrillas");
        System.out.println("11. Reporte de ordenes por categoria y estado");
        System.out.println("12. Reporte de ingresos");
        System.out.println("13. Reporte de jornadas abiertas");
        System.out.println("14. Salir");
    }

    private void procesarOpcion(int opcion) {
        String codigoJornada;
        String codigoOrden;
        switch (opcion) {
            case 1:
                OrdenServicio cotizacion = leerOrden();
                System.out.println(sistema.cotizar(cotizacion));
                int aceptar = leerEntero("Aceptar y registrar esta orden? 1. Si  2. No: ");
                if (aceptar == 1) {
                    sistema.registrarOrden(cotizacion);
                    System.out.println("Orden registrada y cobrada: Q"
                            + cotizacion.getIngresoRegistro().toPlainString());
                } else if (aceptar == 2) {
                    System.out.println("Cotizacion finalizada sin registrar ni cobrar.");
                } else {
                    throw new IllegalArgumentException("Seleccione 1 o 2. No se registro la cotizacion.");
                }
                break;
            case 2:
                OrdenServicio orden = leerOrden();
                sistema.registrarOrden(orden);
                System.out.println("Orden registrada y cobrada: Q" + orden.getIngresoRegistro().toPlainString());
                break;
            case 3:
                String codigo = leerTexto("Codigo de cuadrilla: ");
                BigDecimal capacidad = leerDecimal("Capacidad de horas por jornada: ");
                int certificada = leerEntero("Certificada en refrigeracion? 1. Si  2. No: ");
                if (certificada != 1 && certificada != 2) {
                    throw new IllegalArgumentException("Seleccione 1 o 2 para la certificacion.");
                }
                sistema.registrarCuadrilla(new Cuadrilla(codigo, capacidad, certificada == 1));
                System.out.println("Cuadrilla registrada.");
                break;
            case 4:
                codigoJornada = leerTexto("Codigo de nueva jornada: ");
                String codigoCuadrilla = leerTexto("Codigo de cuadrilla: ");
                System.out.println(sistema.crearJornada(codigoJornada, codigoCuadrilla));
                break;
            case 5:
                codigoJornada = leerTexto("Codigo de jornada: ");
                codigoOrden = leerTexto("Codigo de orden pendiente: ");
                sistema.buscarJornada(codigoJornada).asignarOrden(sistema.buscarOrden(codigoOrden));
                System.out.println("Orden asignada. No se ha registrado ninguna visita ni cargo adicional.");
                break;
            case 6:
                codigoJornada = leerTexto("Codigo de jornada: ");
                codigoOrden = leerTexto("Codigo de orden: ");
                sistema.buscarJornada(codigoJornada).retirarOrden(codigoOrden);
                System.out.println("Orden retirada y pendiente. Los ingresos no cambiaron.");
                break;
            case 7:
                codigoJornada = leerTexto("Codigo de jornada: ");
                sistema.buscarJornada(codigoJornada).iniciar();
                System.out.println("Jornada iniciada. Cada visita desde la segunda suma Q40.00; la primera no genera cargo adicional.");
                break;
            case 8:
                codigoJornada = leerTexto("Codigo de jornada: ");
                codigoOrden = leerTexto("Codigo de orden: ");
                int resultado = leerEntero("Resultado: 1. Completada  2. Visita fallida: ");
                if (resultado != 1 && resultado != 2) {
                    throw new IllegalArgumentException("Seleccione 1 o 2 para el resultado.");
                }
                Jornada jornada = sistema.buscarJornada(codigoJornada);
                jornada.registrarResultado(codigoOrden, resultado == 1
                        ? ResultadoVisita.COMPLETADA : ResultadoVisita.FALLIDA);
                System.out.println("Resultado registrado.");
                System.out.println(sistema.buscarOrden(codigoOrden));
                System.out.println("Estado de jornada: " + jornada.getEstado());
                break;
            case 9:
                System.out.println(sistema.consultarOrdenes());
                break;
            case 10:
                System.out.println(sistema.consultarCuadrillas());
                break;
            case 11:
                System.out.println(sistema.reporteOrdenes());
                break;
            case 12:
                System.out.println(sistema.reporteIngresos());
                break;
            case 13:
                System.out.println(sistema.reporteJornadasAbiertas());
                break;
            case 14:
                System.out.println("Programa finalizado.");
                break;
            default:
                throw new IllegalArgumentException("Seleccione una opcion entre 1 y 14.");
        }
    }

    /** El switch solo construye el subtipo: las reglas viven en las clases. */
    private OrdenServicio leerOrden() {
        System.out.println("Categoria: 1. Diagnostico  2. Instalacion"
                + "  3. Instalacion electrica certificada  4. Mantenimiento de aire");
        int categoria = leerEntero("Categoria: ");
        if (categoria < 1 || categoria > 4) {
            throw new IllegalArgumentException("Seleccione una categoria entre 1 y 4.");
        }
        String codigo = leerTexto("Codigo de orden: ");
        String cliente = leerTexto("Nombre del cliente: ");
        String direccion = leerTexto("Direccion: ");
        BigDecimal horas = leerDecimal("Horas estimadas: ");
        int seleccionZona = leerEntero("Zona: 1. Metropolitana  2. Periferica: ");
        if (seleccionZona != 1 && seleccionZona != 2) {
            throw new IllegalArgumentException("Seleccione una zona valida: 1 o 2.");
        }
        Zona zona = seleccionZona == 1 ? Zona.METROPOLITANA : Zona.PERIFERICA;
        switch (categoria) {
            case 1:
                return new Diagnostico(codigo, cliente, direccion, horas, zona);
            case 2:
                int puntos = leerEntero("Cantidad de puntos: ");
                return new Instalacion(codigo, cliente, direccion, horas, zona, puntos);
            case 3:
                int puntosCertificados = leerEntero("Cantidad de puntos: ");
                BigDecimal materiales = leerDecimal("Valor declarado de materiales: Q");
                return new InstalacionElectricaCertificada(codigo, cliente, direccion,
                        horas, zona, puntosCertificados, materiales);
            case 4:
                int btu = leerEntero("Capacidad del equipo en BTU: ");
                return new MantenimientoAire(codigo, cliente, direccion, horas, zona, btu);
            default:
                throw new IllegalArgumentException("Categoria invalida.");
        }
    }

    private String leerTexto(String mensaje) {
        System.out.print(mensaje);
        String valor = scanner.nextLine().trim();
        if (valor.isEmpty()) {
            throw new IllegalArgumentException("El dato solicitado no puede estar vacio.");
        }
        return valor;
    }

    private int leerEntero(String mensaje) {
        return Integer.parseInt(leerTexto(mensaje));
    }

    private BigDecimal leerDecimal(String mensaje) {
        return new BigDecimal(leerTexto(mensaje));
    }
}
