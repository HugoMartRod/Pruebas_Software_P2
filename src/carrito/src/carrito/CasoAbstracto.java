package carrito;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** Una fila producida por una herramienta combinatoria. */
public final class CasoAbstracto {
    private final String id;
    private final Map<String, String> valores;

    public CasoAbstracto(String id, Map<String, String> valores) {
        this.id = id;
        this.valores = Collections.unmodifiableMap(new LinkedHashMap<>(valores));
    }

    public String getId() {
        return id;
    }

    public Map<String, String> getValores() {
        return valores;
    }

    public String valor(String parametro) {
        String valor = valores.get(parametro);
        if (valor == null) {
            throw new IllegalArgumentException(
                    "El caso " + id + " no contiene el parametro '" + parametro + "'.");
        }
        return valor;
    }

    @Override
    public String toString() {
        return id + " " + valores;
    }
}
