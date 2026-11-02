package carrito;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Secuencia concreta de operaciones obtenida al materializar un caso abstracto. */
public final class CasoConcreto {
    private final String id;
    private final List<OperacionCarrito> operaciones;

    public CasoConcreto(String id, List<OperacionCarrito> operaciones) {
        this.id = id;
        this.operaciones = Collections.unmodifiableList(new ArrayList<>(operaciones));
    }

    public String getId() {
        return id;
    }

    public List<OperacionCarrito> getOperaciones() {
        return operaciones;
    }
}
