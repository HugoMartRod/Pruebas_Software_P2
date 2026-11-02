package carrito;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;

class CarritoCompraManualTest {

    private CarritoCompra carrito;
    private CarritoCompra.Producto manzana;
    private CarritoCompra.Producto naranja;

    @BeforeEach
    void setUp() {
        // Se ejecuta antes de cada @Test para garantizar un entorno limpio
        carrito = new CarritoCompra();
        manzana = CatalogoProductos.crearProducto("manzana");
        naranja = CatalogoProductos.crearProducto("naranja");
    }

    @Test
    void estadoInicial() {
        assertTrue(carrito.getProductos().isEmpty(), "El carrito recién creado debe estar vacío");
        assertEquals(BigDecimal.ZERO, carrito.getValorTotal(), "El valor inicial debe ser cero");
        assertEquals(0, carrito.getNumeroProductosDistintos(), "No debe haber ningún producto presente");
    }

    @Test
    void adicionDeProductos() {
        // Añadir una unidad
        carrito.anadirProducto(manzana, 1);
        assertTrue(carrito.contieneProducto(manzana));
        assertEquals(1, carrito.getCantidad(manzana));

        // Añadir varias unidades del mismo producto (se acumulan)
        carrito.anadirProducto(manzana, 2);
        assertEquals(3, carrito.getCantidad(manzana), "Las cantidades deben acumularse");

        // Añadir producto distinto
        carrito.anadirProducto(naranja, 1);
        assertEquals(2, carrito.getNumeroProductosDistintos());
        
        // Comprobar actualización del valor total (3 manzanas * 1€ + 1 naranja * 2€ = 5€)
        assertEquals(BigDecimal.valueOf(5), carrito.getValorTotal());
    }

    @Test
    void eliminacion() {
        carrito.anadirProducto(manzana, 2);
        carrito.anadirProducto(naranja, 1);
        
        // Eliminar un producto existente
        carrito.eliminarProducto(manzana);
        assertFalse(carrito.contieneProducto(manzana), "Se deben eliminar todas sus unidades");
        assertEquals(0, carrito.getCantidad(manzana));
        
        // Comprobar que los demás no se modifican y el total se actualiza
        assertTrue(carrito.contieneProducto(naranja));
        assertEquals(BigDecimal.valueOf(2), carrito.getValorTotal());
    }

    @Test
    void entradasInvalidas() {
        // Producto null
        assertThrows(NullPointerException.class, () -> carrito.anadirProducto(null, 1));
        
        // Cantidad cero
        assertThrows(IllegalArgumentException.class, () -> carrito.anadirProducto(manzana, 0));
        
        // Cantidad negativa
        assertThrows(IllegalArgumentException.class, () -> carrito.anadirProducto(manzana, -5));
        
        // Eliminar producto no presente
        assertThrows(IllegalArgumentException.class, () -> carrito.eliminarProducto(naranja));
    }
}