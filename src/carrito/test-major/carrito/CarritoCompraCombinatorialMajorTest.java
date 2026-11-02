package carrito;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import static org.junit.Assert.assertEquals;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.junit.runners.Parameterized.Parameters;

/**
 * JUnit 4 parameterized compatibility template for Major.
 *
 * Replace the demo path with the same ACTS/PICT data used by the completed
 * JUnit 6 CarritoCompraCombinatorialTest and port its materialization,
 * execution and assertions without changing their semantics.
 */
@RunWith(Parameterized.class)
public class CarritoCompraCombinatorialMajorTest {

    private final CasoAbstracto caso;

    public CarritoCompraCombinatorialMajorTest(CasoAbstracto caso) {
        this.caso = caso;
    }

    @Parameters(name = "{0}")
    public static Collection<Object[]> casos() throws Exception {
        List<CasoAbstracto> leidos =
                LectorCasos.leer(Path.of("resources/casos/acts_t2.csv"));
        List<Object[]> parametros = new ArrayList<Object[]>();
        for (CasoAbstracto caso : leidos) {
            parametros.add(new Object[] { caso });
        }
        return parametros;
    }

    @Test
    public void ejecutarCasoCombinatorio() throws Exception {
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

            assertEquals("Discrepancia de error en la operacion " + (i + 1) + " (" + op + ")",
                    errorEsperado == null, errorObtenido == null);
            assertEquals("Discrepancia en productos tras la operacion " + (i + 1),
                    oraculo.getProductos(), sut.getProductos());
            assertEquals("Discrepancia en el valor total tras la operacion " + (i + 1),
                    0, oraculo.getValorTotal().compareTo(sut.getValorTotal()));
        }
    }
}
