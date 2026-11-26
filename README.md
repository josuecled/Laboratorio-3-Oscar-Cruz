# Laboratorio 3 - Herencia - TecniHogar

Aplicación de consola en Java para cotizar y registrar servicios, organizar
jornadas, controlar visitas y consultar reportes de órdenes e ingresos.

## Requisitos

- JDK 8 o posterior, con `java` y `javac` disponibles en la terminal.
- No necesita bibliotecas externas, archivos de datos ni base de datos.

## Compilar y ejecutar

Abra una terminal dentro de la carpeta `java`, donde se encuentran todos los
archivos `.java`, y ejecute:

```bash
javac -encoding UTF-8 *.java
java Principal
```

Si coloca todos los `.java` en la raíz de su repositorio, ejecute los mismos
comandos desde esa raíz. No mezcle estos archivos con los de otros laboratorios.

## Uso

El menú permanece disponible hasta elegir la opción 14. Los decimales se ingresan
con punto. Las opciones de zona, categoría, certificación y resultado se eligen
con los números mostrados en pantalla. Los códigos se comparan sin distinguir
mayúsculas y minúsculas y se eliminan sus espacios exteriores.

La opción 1 cotiza sin registrar ni cobrar. Solo si se acepta expresamente la
cotización se registra y cobra la orden; la opción 2 permite registrar directamente.
Las opciones 3 a 8 administran cuadrillas, jornadas y visitas; las opciones 9 a 13
consultan datos y reportes.

## Datos iniciales

Cada ejecución comienza con ocho órdenes pendientes, sin visitas y sin ingresos
registrados, y con tres cuadrillas. Los datos se conservan únicamente en memoria
y se restablecen al volver a ejecutar el programa.

| Código | Categoría | Zona | Horas estimadas | Datos específicos | Costo cotizado | Días hábiles |
| --- | --- | --- | --- | --- | --- | --- |
| D01 | Diagnóstico | Metropolitana | 1.0 | — | Q150.00 | 1 |
| D02 | Diagnóstico | Periférica | 1.5 | — | Q225.00 | 2 |
| I01 | Instalación | Metropolitana | 2.5 | 5 puntos | Q460.00 | 3 |
| I02 | Instalación | Periférica | 1.2 | 1 punto | Q355.00 | 5 |
| E01 | Instalación eléctrica certificada | Metropolitana | 2.5 | 5 puntos y materiales Q2000.00 | Q680.00 | 5 |
| E02 | Instalación eléctrica certificada | Periférica | 3 | 2 puntos y materiales Q3500.00 | Q740.00 | 7 |
| M01 | Mantenimiento de aire acondicionado | Metropolitana | 2 | 12000 BTU | Q400.00 | 2 |
| M02 | Mantenimiento de aire acondicionado | Metropolitana | 1.5 | 24000 BTU | Q345.00 | 2 |

| Cuadrilla | Capacidad por jornada | Certificación en refrigeración |
| --- | --- | --- |
| C01 | 8 horas | Sí |
| C02 | 6 horas | No |
| C03 | 4 horas | Sí |

Los costos cotizados de esta tabla no se contabilizan como ingresos de la carga
inicial. Los ingresos por registro aparecen únicamente al aceptar o registrar
órdenes nuevas. Cada visita desde la segunda añade Q40.00 cuando se inicia la
jornada correspondiente. Asignar o retirar una orden no cobra una visita.

## Ejemplo de comprobación

1. Consulte la opción 12: todos los ingresos iniciales son Q0.00.
2. Cree la jornada J01 con C03, asigne I01 e iníciela. Consume 2.5 horas de
   capacidad, aunque su cotización factura 4 horas. La primera visita no añade
   ingresos por visitas adicionales.
3. Registre una visita fallida de I01. La jornada se cierra y la orden vuelve a
   pendiente.
4. Cree J02 con C03 y asigne I01. El ingreso adicional sigue en Q0.00 hasta iniciar
   J02; entonces pasa a Q40.00.
5. Registre un resultado completado para cerrar J02.

Para probar la restricción de refrigeración, intente asignar M01 a una jornada
de C02: se rechaza sin modificar la orden ni los ingresos.

## Organización de las clases

`OrdenServicio` define el estado común y el contrato polimórfico. `Diagnostico`,
`Instalacion`, `InstalacionElectricaCertificada` y `MantenimientoAire` implementan
las reglas particulares; la instalación certificada hereda de `Instalacion`.
`Jornada`, `Visita` y `Cuadrilla` modelan el trabajo. `SistemaTecniHogar` conserva
los registros y genera reportes. `Principal` contiene `main` y el menú.
Los cuatro archivos de enumeraciones representan zonas, estados y resultados.

## Entrega en GitHub

El repositorio público debe contener todos los `.java` y este `README.md`.
En Canvas se entrega el enlace al repositorio junto con el PDF de análisis,
UML y evidencia de pruebas.
