package carrito;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

/** Catalogo fijo definido en el enunciado de P1. */
public final class CatalogoProductos {
    private static final Map<String, BigDecimal> PRECIOS = new LinkedHashMap<>();

    static {
        PRECIOS.put("manzana", BigDecimal.valueOf(1));
        PRECIOS.put("naranja", BigDecimal.valueOf(2));
        PRECIOS.put("chocolate", BigDecimal.valueOf(4));
    }

    private CatalogoProductos() {
    }

    public static CarritoCompra.Producto crearProducto(String nombre) {
        if (nombre == null) {
            return null;
        }
        BigDecimal precio = PRECIOS.get(nombre.toLowerCase());
        if (precio == null) {
            throw new IllegalArgumentException("Producto fuera del catalogo: " + nombre);
        }
        return new CarritoCompra.Producto(nombre.toLowerCase(), precio);
    }

    public static BigDecimal precio(String nombre) {
        if (nombre == null) {
            throw new IllegalArgumentException("No existe precio para un producto null.");
        }
        BigDecimal precio = PRECIOS.get(nombre.toLowerCase());
        if (precio == null) {
            throw new IllegalArgumentException("Producto fuera del catalogo: " + nombre);
        }
        return precio;
    }
}
