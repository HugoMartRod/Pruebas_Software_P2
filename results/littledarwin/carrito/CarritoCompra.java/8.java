/* LittleDarwin generated order-1 mutant
mutant type: RelationalOperatorReplacement
----> before:             if (linea.producto.getPrecio().compareTo(producto.getPrecio()) != 0) {
----> after:             if (linea.producto.getPrecio().compareTo(producto.getPrecio()) == 0) {
----> line number in original file: 64
----> mutated node: 1136

*/

package carrito;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/** Implementacion correcta de CarritoCompra. */
public class CarritoCompra {

    public static final class Producto {
        private final String nombre;
        private final BigDecimal precio;

        public Producto(String nombre, BigDecimal precio) {
            if (nombre == null || nombre.isBlank()) {
                throw new IllegalArgumentException("El nombre del producto no puede estar vacio.");
            }
            Objects.requireNonNull(precio, "El precio no puede ser null.");
            if (precio.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("El precio debe ser mayor que cero.");
            }
            this.nombre = nombre;
            this.precio = precio;
        }

        public Producto(String nombre, double precio) {
            this(nombre, BigDecimal.valueOf(precio));
        }

        public String getNombre() {
            return nombre;
        }

        public BigDecimal getPrecio() {
            return precio;
        }
    }

    private static final class LineaCarrito {
        private final Producto producto;
        private int cantidad;

        private LineaCarrito(Producto producto, int cantidad) {
            this.producto = producto;
            this.cantidad = cantidad;
        }
    }

    private final Map<String, LineaCarrito> productos = new LinkedHashMap<>();
    private BigDecimal valorTotal = BigDecimal.ZERO;

    public void anadirProducto(Producto producto, int cantidad) {
        Objects.requireNonNull(producto, "El producto no puede ser null.");
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que cero.");
        }

        LineaCarrito linea = productos.get(producto.getNombre());
        if (linea == null) {
            productos.put(producto.getNombre(), new LineaCarrito(producto, cantidad));
        } else {
            if (linea.producto.getPrecio().compareTo(producto.getPrecio()) == 0) {
                throw new IllegalArgumentException(
                        "Un producto con el mismo nombre debe mantener el mismo precio.");
            }
            linea.cantidad = linea.cantidad + cantidad;
        }
        recalcularValorTotal();
    }

    public void eliminarProducto(Producto producto) {
        Objects.requireNonNull(producto, "El producto no puede ser null.");
        LineaCarrito eliminada = productos.remove(producto.getNombre());
        if (eliminada == null) {
            throw new IllegalArgumentException("El producto no esta presente en el carrito.");
        }
        recalcularValorTotal();
    }

    public int getCantidad(Producto producto) {
        Objects.requireNonNull(producto, "El producto no puede ser null.");
        LineaCarrito linea = productos.get(producto.getNombre());
        return linea == null ? 0 : linea.cantidad;
    }

    public int getCantidad(String nombreProducto) {
        if (nombreProducto == null || nombreProducto.isBlank()) {
            throw new IllegalArgumentException("El nombre del producto no puede estar vacio.");
        }
        LineaCarrito linea = productos.get(nombreProducto);
        return linea == null ? 0 : linea.cantidad;
    }

    public boolean contieneProducto(Producto producto) {
        Objects.requireNonNull(producto, "El producto no puede ser null.");
        return productos.containsKey(producto.getNombre());
    }

    public BigDecimal getValorTotal() {
        return valorTotal;
    }

    public int getNumeroProductosDistintos() {
        return productos.size();
    }

    public Map<String, Integer> getProductos() {
        Map<String, Integer> resultado = new LinkedHashMap<>();
        for (Map.Entry<String, LineaCarrito> entrada : productos.entrySet()) {
            resultado.put(entrada.getKey(), entrada.getValue().cantidad);
        }
        return Collections.unmodifiableMap(resultado);
    }

    public void vaciar() {
        productos.clear();
        valorTotal = BigDecimal.ZERO;
    }

    private void recalcularValorTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (LineaCarrito linea : productos.values()) {
            total = total.add(linea.producto.getPrecio()
                    .multiply(BigDecimal.valueOf(linea.cantidad)));
        }
        valorTotal = total;
    }
}
