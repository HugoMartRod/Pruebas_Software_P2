package carrito;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ServicioCheckoutTest {

    private PasarelaPago pasarelaMock;
    private ServicioCheckout servicio;
    private CarritoCompra carrito;
    private CarritoCompra.Producto manzana;

    @BeforeEach
    void setUp() {
        // 1. Creamos el doble de prueba (mock) de la pasarela
        pasarelaMock = mock(PasarelaPago.class);
        
        // 2. Inyectamos el mock en nuestro ServicioCheckout
        servicio = new ServicioCheckout(pasarelaMock);
        
        carrito = new CarritoCompra();
        manzana = CatalogoProductos.crearProducto("manzana");
    }

    @Test
    void carritoVacioNoCobra() {
        boolean resultado = servicio.realizarPago(carrito);
        
        assertFalse(resultado, "No se debe procesar el pago si el carrito está vacío");
        // Verificamos que NUNCA se llama al método cobrar del mock
        verify(pasarelaMock, never()).cobrar(any());
    }

    @Test
    void carritoConProductosRealizaUnUnicoCobro() {
        carrito.anadirProducto(manzana, 2); // 2 manzanas = 2 euros
        
        servicio.realizarPago(carrito);
        
        // Verificamos que se llama EXACTAMENTE 1 vez con el importe correcto
        verify(pasarelaMock, times(1)).cobrar(BigDecimal.valueOf(2));
        verifyNoMoreInteractions(pasarelaMock);
    }

    @Test
    void pagoCorrectoVaciaCarrito() {
        carrito.anadirProducto(manzana, 2);
        
        // Programamos el mock: cuando intenten cobrar, devolverá true (éxito)
        when(pasarelaMock.cobrar(any())).thenReturn(true);
        
        boolean resultado = servicio.realizarPago(carrito);
        
        assertTrue(resultado);
        // Verificamos que el carrito se ha vaciado
        assertEquals(0, carrito.getNumeroProductosDistintos());
        assertEquals(BigDecimal.ZERO, carrito.getValorTotal());
    }

    @Test
    void pagoFallidoConservaCarrito() {
        carrito.anadirProducto(manzana, 2);
        
        // Programamos el mock: cuando intenten cobrar, devolverá false (rechazado)
        when(pasarelaMock.cobrar(any())).thenReturn(false);
        
        boolean resultado = servicio.realizarPago(carrito);
        
        assertFalse(resultado);
        // Verificamos que el carrito NO se ha vaciado
        assertEquals(1, carrito.getNumeroProductosDistintos());
        assertEquals(BigDecimal.valueOf(2), carrito.getValorTotal());
    }
    
    @Test
    void precondicionesNull() {
        // Verificamos que aplican programación defensiva
        assertThrows(NullPointerException.class, () -> new ServicioCheckout(null));
        assertThrows(NullPointerException.class, () -> servicio.realizarPago(null));
    }
}