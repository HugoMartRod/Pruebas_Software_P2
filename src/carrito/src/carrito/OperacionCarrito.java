package carrito;

/** Una operacion concreta que se ejecutara sobre el carrito. */
public final class OperacionCarrito {
    public enum Tipo {
        ANADIR,
        ELIMINAR
    }

    private final Tipo tipo;
    private final String producto;
    private final int cantidad;

    private OperacionCarrito(Tipo tipo, String producto, int cantidad) {
        this.tipo = tipo;
        this.producto = producto;
        this.cantidad = cantidad;
    }

    public static OperacionCarrito anadir(String producto, int cantidad) {
        return new OperacionCarrito(Tipo.ANADIR, producto, cantidad);
    }

    public static OperacionCarrito eliminar(String producto) {
        return new OperacionCarrito(Tipo.ELIMINAR, producto, 0);
    }

    /** Permite representar un producto null en un caso negativo. */
    public static OperacionCarrito anadirNull(int cantidad) {
        return new OperacionCarrito(Tipo.ANADIR, null, cantidad);
    }

    /** Permite representar un producto null en un caso negativo. */
    public static OperacionCarrito eliminarNull() {
        return new OperacionCarrito(Tipo.ELIMINAR, null, 0);
    }

    public Tipo getTipo() {
        return tipo;
    }

    public String getProducto() {
        return producto;
    }

    public int getCantidad() {
        return cantidad;
    }

    @Override
    public String toString() {
        if (tipo == Tipo.ANADIR) {
            return "ANADIR(" + producto + ", " + cantidad + ")";
        }
        return "ELIMINAR(" + producto + ")";
    }
}
