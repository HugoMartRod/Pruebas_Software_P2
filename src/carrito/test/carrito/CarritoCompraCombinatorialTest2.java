package carrito;

import java.util.stream.Stream;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/** Plantilla del Apartado 2.3-2.5. */
class CarritoCompraCombinatorialTest2 {
    static Stream<CasoAbstracto> casos() {
        // TODO: cargar uno de los ficheros ACTS/PICT de resources/casos
        return Stream.empty();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("casos")
    @Disabled("TODO: completar materializacion, ejecucion y aserciones")
    void ejecutarCasoCombinatorio(CasoAbstracto caso) {
        // TODO
    }
}
