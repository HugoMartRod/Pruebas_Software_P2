package carrito;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.math.BigDecimal;
import org.junit.Test;

/**
 * Minimal JUnit 4 smoke tests used only to validate the Major/JDK 11 setup.
 *
 * These tests are intentionally NOT part of the final Major mutation analysis.
 */
public class CarritoCompraMajorSmokeCheck {

    @Test
    public void carritoNuevoEstaVacio() {
        CarritoCompra carrito = new CarritoCompra();
        assertEquals(0, carrito.getNumeroProductosDistintos());
        assertEquals(0, BigDecimal.ZERO.compareTo(carrito.getValorTotal()));
        assertTrue(carrito.getProductos().isEmpty());
    }

    @Test
    public void anadirProductoActualizaCantidadYTotal() {
        CarritoCompra carrito = new CarritoCompra();
        CarritoCompra.Producto manzana =
                new CarritoCompra.Producto("manzana", BigDecimal.ONE);

        carrito.anadirProducto(manzana, 2);

        assertEquals(2, carrito.getCantidad(manzana));
        assertEquals(1, carrito.getNumeroProductosDistintos());
        assertEquals(0, BigDecimal.valueOf(2).compareTo(carrito.getValorTotal()));
    }
}
