package carrito;

import java.util.Objects;

/** Servicio de checkout utilizado en el Apartado 4. */
public final class ServicioCheckout {
    private final PasarelaPago pasarelaPago;

    public ServicioCheckout(PasarelaPago pasarelaPago) {
        this.pasarelaPago = Objects.requireNonNull(pasarelaPago, "La pasarela no puede ser null.");
    }

    /**
     * Intenta pagar el contenido del carrito.
     *
     * @return true si se ha realizado el cobro; false si el carrito estaba vacio
     *         o la pasarela rechazo el pago.
     */
    public boolean realizarPago(CarritoCompra carrito) {
        Objects.requireNonNull(carrito, "El carrito no puede ser null.");
        if (carrito.getNumeroProductosDistintos() == 0) {
            return false;
        }
        boolean cobrado = pasarelaPago.cobrar(carrito.getValorTotal());
        if (cobrado) {
            carrito.vaciar();
        }
        return cobrado;
    }
}
