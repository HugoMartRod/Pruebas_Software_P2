package carrito;

import java.math.BigDecimal;

/** Dependencia externa utilizada por ServicioCheckout. */
public interface PasarelaPago {
    boolean cobrar(BigDecimal importe);
}
