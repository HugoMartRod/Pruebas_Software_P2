package carrito;

import java.io.PrintWriter;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Ejecuta un conjunto de casos materializados y registra PASS/FAIL. */
public final class EjecutarCasos {
    private EjecutarCasos() {
    }

    public static void main(String[] args) throws Exception {
        if (args.length < 1 || args.length > 2) {
            System.err.println("Uso: java EjecutarCasos <casos.tsv|csv> [resultado.txt]");
            System.exit(2);
        }

        List<CasoAbstracto> casos = LectorCasos.leer(Path.of(args[0]));
        PrintWriter salida = args.length == 2
                ? new PrintWriter(args[1], StandardCharsets.UTF_8)
                : new PrintWriter(System.out, true);

        int correctos = 0;
        for (CasoAbstracto abstracto : casos) {
            CasoConcreto concreto = AdaptadorCasos.materializar(abstracto);
            Resultado resultado = ejecutar(concreto);
            escribirResultado(salida, abstracto, concreto, resultado);
            if (resultado.pass) {
                correctos++;
            }
        }

        salida.println("RESUMEN: " + correctos + "/" + casos.size() + " casos PASS");
        salida.flush();
        if (args.length == 2) {
            salida.close();
        }
    }

    private static Resultado ejecutar(CasoConcreto caso) {
        CarritoCompra sut = new CarritoCompra();
        OraculoCarrito oraculo = new OraculoCarrito();
        List<String> incidencias = new ArrayList<>();

        for (int i = 0; i < caso.getOperaciones().size(); i++) {
            OperacionCarrito op = caso.getOperaciones().get(i);
            RuntimeException errorEsperado = null;
            RuntimeException errorObtenido = null;

            try {
                oraculo.aplicar(op);
            } catch (RuntimeException ex) {
                errorEsperado = ex;
            }

            try {
                aplicarAlSut(sut, op);
            } catch (RuntimeException ex) {
                errorObtenido = ex;
            }

            if ((errorEsperado == null) != (errorObtenido == null)) {
                incidencias.add("Operacion " + (i + 1) + " " + op
                        + ": comportamiento de error distinto. Esperado="
                        + describir(errorEsperado) + ", obtenido=" + describir(errorObtenido));
                break;
            }

            // Tanto si la operacion era valida como si ambos lados la rechazaron,
            // el estado observable debe coincidir. En un caso invalido esto permite
            // detectar implementaciones que modifican el carrito antes de lanzar el error.
            compararEstado(sut, oraculo, i + 1, incidencias);
            if (!incidencias.isEmpty()) {
                break;
            }
        }

        return new Resultado(incidencias.isEmpty(), oraculo.getProductos(),
                oraculo.getValorTotal(), sut.getProductos(), sut.getValorTotal(), incidencias);
    }

    private static void aplicarAlSut(CarritoCompra sut, OperacionCarrito op) {
        CarritoCompra.Producto producto = CatalogoProductos.crearProducto(op.getProducto());
        if (op.getTipo() == OperacionCarrito.Tipo.ANADIR) {
            sut.anadirProducto(producto, op.getCantidad());
        } else {
            sut.eliminarProducto(producto);
        }
    }

    private static void compararEstado(CarritoCompra sut, OraculoCarrito oraculo,
            int numeroOperacion, List<String> incidencias) {
        if (!sut.getProductos().equals(oraculo.getProductos())) {
            incidencias.add("Tras la operacion " + numeroOperacion
                    + ": productos esperados=" + oraculo.getProductos()
                    + ", obtenidos=" + sut.getProductos());
        }
        if (sut.getValorTotal().compareTo(oraculo.getValorTotal()) != 0) {
            incidencias.add("Tras la operacion " + numeroOperacion
                    + ": valor total esperado=" + oraculo.getValorTotal()
                    + ", obtenido=" + sut.getValorTotal());
        }
    }

    private static String describir(RuntimeException ex) {
        return ex == null ? "sin error" : ex.getClass().getSimpleName();
    }

    private static void escribirResultado(PrintWriter salida, CasoAbstracto abstracto,
            CasoConcreto concreto, Resultado resultado) {
        salida.println("============================================================");
        salida.println("Caso: " + abstracto.getId());
        salida.println("Abstracto: " + abstracto.getValores());
        salida.println("Operaciones: " + concreto.getOperaciones());
        salida.println("Esperado productos: " + resultado.productosEsperados);
        salida.println("Obtenido productos: " + resultado.productosObtenidos);
        salida.println("Esperado total: " + resultado.totalEsperado);
        salida.println("Obtenido total: " + resultado.totalObtenido);
        salida.println(resultado.pass ? "PASS" : "FAIL");
        for (String incidencia : resultado.incidencias) {
            salida.println("  - " + incidencia);
        }
    }

    private static final class Resultado {
        private final boolean pass;
        private final Map<String, Integer> productosEsperados;
        private final BigDecimal totalEsperado;
        private final Map<String, Integer> productosObtenidos;
        private final BigDecimal totalObtenido;
        private final List<String> incidencias;

        private Resultado(boolean pass, Map<String, Integer> productosEsperados,
                BigDecimal totalEsperado, Map<String, Integer> productosObtenidos,
                BigDecimal totalObtenido, List<String> incidencias) {
            this.pass = pass;
            this.productosEsperados = productosEsperados;
            this.totalEsperado = totalEsperado;
            this.productosObtenidos = productosObtenidos;
            this.totalObtenido = totalObtenido;
            this.incidencias = incidencias;
        }
    }
}
