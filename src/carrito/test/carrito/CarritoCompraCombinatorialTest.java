package carrito;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Path;
import java.util.stream.Stream;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class CarritoCompraCombinatorialTest {

    static Stream<CasoAbstracto> casos() throws Exception {
        // Carga el fichero generado por ACTS de la Práctica 1
        return LectorCasos.leer(Path.of("resources/casos/acts_t2.csv")).stream();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("casos")
    void ejecutarCasoCombinatorio(CasoAbstracto caso) {
        CasoConcreto concreto = AdaptadorCasos.materializar(caso);
        CarritoCompra sut = new CarritoCompra();
        OraculoCarrito oraculo = new OraculoCarrito();

        for (int i = 0; i < concreto.getOperaciones().size(); i++) {
            OperacionCarrito op = concreto.getOperaciones().get(i);
            RuntimeException errorEsperado = null;
            RuntimeException errorObtenido = null;

            try {
                oraculo.aplicar(op);
            } catch (RuntimeException ex) {
                errorEsperado = ex;
            }

            try {
                CarritoCompra.Producto producto = CatalogoProductos.crearProducto(op.getProducto());
                if (op.getTipo() == OperacionCarrito.Tipo.ANADIR) {
                    sut.anadirProducto(producto, op.getCantidad());
                } else {
                    sut.eliminarProducto(producto);
                }
            } catch (RuntimeException ex) {
                errorObtenido = ex;
            }

            // 1. Verificamos que si el oráculo falla (entradas inválidas), el SUT también lo haga
            assertEquals(errorEsperado == null, errorObtenido == null, 
                    "Discrepancia de comportamiento de error en la operación " + (i + 1) + " (" + op + ")");

            // 2. El estado observable (oráculo independiente) debe coincidir siempre, incluso si falló la operación
            assertEquals(oraculo.getProductos(), sut.getProductos(), 
                    "Discrepancia en productos tras la operación " + (i + 1));
            
            assertEquals(0, oraculo.getValorTotal().compareTo(sut.getValorTotal()), 
                    "Discrepancia en el valor total tras la operación " + (i + 1));
        }
    }
}