package carrito;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.fail;
import static org.junit.Assert.assertTrue;

import java.math.BigDecimal;

import org.junit.Before;
import org.junit.Test;

/** Equivalente JUnit 4 de CarritoCompraManualTest (JUnit 6), para Major. */
public class CarritoCompraManualMajorTest {

    private CarritoCompra carrito;
    private CarritoCompra.Producto manzana;
    private CarritoCompra.Producto naranja;

    @Before
    public void setUp() {
        carrito = new CarritoCompra();
        manzana = CatalogoProductos.crearProducto("manzana");
        naranja = CatalogoProductos.crearProducto("naranja");
    }

    @Test
    public void estadoInicial() {
        assertTrue(carrito.getProductos().isEmpty());
        assertEquals(BigDecimal.ZERO, carrito.getValorTotal());
        assertEquals(0, carrito.getNumeroProductosDistintos());
    }

    @Test
    public void adicionDeProductos() {
        carrito.anadirProducto(manzana, 1);
        assertTrue(carrito.contieneProducto(manzana));
        assertEquals(1, carrito.getCantidad(manzana));

        carrito.anadirProducto(manzana, 2);
        assertEquals(3, carrito.getCantidad(manzana));

        carrito.anadirProducto(naranja, 1);
        assertEquals(2, carrito.getNumeroProductosDistintos());
        assertEquals(BigDecimal.valueOf(5), carrito.getValorTotal());
    }

    @Test
    public void eliminacion() {
        carrito.anadirProducto(manzana, 2);
        carrito.anadirProducto(naranja, 1);

        carrito.eliminarProducto(manzana);
        assertFalse(carrito.contieneProducto(manzana));
        assertEquals(0, carrito.getCantidad(manzana));

        assertTrue(carrito.contieneProducto(naranja));
        assertEquals(BigDecimal.valueOf(2), carrito.getValorTotal());
    }

    // JUnit 4 < 4.13 (el de Major) no tiene assertThrows.
    private static void assertThrows(Class<? extends RuntimeException> tipo, Runnable accion) {
        try {
            accion.run();
        } catch (RuntimeException ex) {
            assertTrue(tipo.isInstance(ex));
            return;
        }
        fail("Se esperaba " + tipo.getSimpleName());
    }

    @Test
    public void entradasInvalidas() {
        assertThrows(NullPointerException.class, () -> carrito.anadirProducto(null, 1));
        assertThrows(IllegalArgumentException.class, () -> carrito.anadirProducto(manzana, 0));
        assertThrows(IllegalArgumentException.class, () -> carrito.anadirProducto(manzana, -5));
        assertThrows(IllegalArgumentException.class, () -> carrito.eliminarProducto(naranja));
    }
}
