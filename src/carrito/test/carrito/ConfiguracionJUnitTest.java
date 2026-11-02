package carrito;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

/** Pruebas minimas ya completas para comprobar los perfiles JUnit 5 y JUnit 6. */
class ConfiguracionJUnitTest {
    @Test
    void carritoNuevoTieneValorCero() {
        CarritoCompra carrito = new CarritoCompra();
        assertEquals(0, carrito.getValorTotal().compareTo(BigDecimal.ZERO));
    }

    @Test
    void sePuedeAnadirUnaManzana() {
        CarritoCompra carrito = new CarritoCompra();
        CarritoCompra.Producto manzana = CatalogoProductos.crearProducto("manzana");
        carrito.anadirProducto(manzana, 1);
        assertTrue(carrito.contieneProducto(manzana));
    }
}
