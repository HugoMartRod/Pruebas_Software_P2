package carrito;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.math.BigDecimal;
import org.junit.Test;

/** JUnit 4 compatibility version of ConfiguracionJUnitTest for Major. */
public class ConfiguracionJUnitMajorTest {

    @Test
    public void carritoNuevoTieneValorCero() {
        CarritoCompra carrito = new CarritoCompra();
        assertEquals(0, carrito.getValorTotal().compareTo(BigDecimal.ZERO));
    }

    @Test
    public void sePuedeAnadirUnaManzana() {
        CarritoCompra carrito = new CarritoCompra();
        CarritoCompra.Producto manzana = CatalogoProductos.crearProducto("manzana");
        carrito.anadirProducto(manzana, 1);
        assertTrue(carrito.contieneProducto(manzana));
    }
}
