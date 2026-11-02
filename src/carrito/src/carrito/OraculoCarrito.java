package carrito;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Oraculo independiente del SUT.
 *
 * Mantiene solo la especificacion observable: cantidades y suma cantidad*precio.
 * No consulta ni reutiliza el estado interno de CarritoCompra.
 */
public final class OraculoCarrito {
    private final Map<String, Integer> cantidades = new LinkedHashMap<>();

    public void aplicar(OperacionCarrito operacion) {
        String nombre = operacion.getProducto();

        if (operacion.getTipo() == OperacionCarrito.Tipo.ANADIR) {
            if (nombre == null) {
                throw new IllegalArgumentException("El producto no puede ser null.");
            }
            if (operacion.getCantidad() <= 0) {
                throw new IllegalArgumentException("La cantidad debe ser mayor que cero.");
            }
            // Valida tambien que el producto pertenezca al catalogo.
            CatalogoProductos.precio(nombre);
            cantidades.merge(nombre.toLowerCase(), operacion.getCantidad(), Integer::sum);
            return;
        }

        if (nombre == null) {
            throw new IllegalArgumentException("El producto no puede ser null.");
        }
        CatalogoProductos.precio(nombre);
        Integer eliminada = cantidades.remove(nombre.toLowerCase());
        if (eliminada == null) {
            throw new IllegalArgumentException("El producto no esta presente en el carrito.");
        }
    }

    public Map<String, Integer> getProductos() {
        return Collections.unmodifiableMap(new LinkedHashMap<>(cantidades));
    }

    public BigDecimal getValorTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (Map.Entry<String, Integer> entrada : cantidades.entrySet()) {
            BigDecimal subtotal = CatalogoProductos.precio(entrada.getKey())
                    .multiply(BigDecimal.valueOf(entrada.getValue()));
            total = total.add(subtotal);
        }
        return total;
    }
}
