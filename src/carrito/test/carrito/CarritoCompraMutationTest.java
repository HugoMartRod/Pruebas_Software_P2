package carrito;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;

/** Pruebas añadidas en el Apartado 7.5 a partir de los mutantes de PITest. */
class CarritoCompraMutationTest {

    private CarritoCompra carrito;
    private CarritoCompra.Producto manzana;

    @BeforeEach
    void setUp() {
        carrito = new CarritoCompra();
        manzana = CatalogoProductos.crearProducto("manzana");
    }

    // Mutante superviviente: línea 21, "<= 0" -> "< 0" (frontera del precio).
    @Test
    void precioCeroEsInvalido() {
        assertThrows(IllegalArgumentException.class,
                () -> new CarritoCompra.Producto("gratis", BigDecimal.ZERO));
    }

    // Mutante de LittleDarwin: línea 17, "||" -> "&&" en la validación del nombre.
    @Test
    void nombreDeProductoNuloOVacioEsInvalido() {
        assertThrows(IllegalArgumentException.class,
                () -> new CarritoCompra.Producto(null, BigDecimal.ONE));
        assertThrows(IllegalArgumentException.class,
                () -> new CarritoCompra.Producto("", BigDecimal.ONE));
        assertThrows(IllegalArgumentException.class,
                () -> new CarritoCompra.Producto("   ", BigDecimal.ONE));
    }

    // Mutantes sin cobertura: líneas 89 y 93, getCantidad(String).
    @Test
    void cantidadPorNombre() {
        carrito.anadirProducto(manzana, 3);
        assertEquals(3, carrito.getCantidad("manzana"));
        assertEquals(0, carrito.getCantidad("naranja"));
        assertThrows(IllegalArgumentException.class, () -> carrito.getCantidad((String) null));
        assertThrows(IllegalArgumentException.class, () -> carrito.getCantidad("  "));
    }

    // Mutante sin cobertura: línea 118, vaciar() sin eliminar las líneas.
    @Test
    void vaciarDejaElCarritoComoRecienCreado() {
        carrito.anadirProducto(manzana, 2);
        carrito.vaciar();
        assertEquals(0, carrito.getNumeroProductosDistintos());
        assertFalse(carrito.contieneProducto(manzana));
        assertEquals(0, carrito.getCantidad(manzana));
        assertEquals(BigDecimal.ZERO, carrito.getValorTotal());
    }
}
