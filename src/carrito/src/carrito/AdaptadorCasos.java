package carrito;

import java.util.ArrayList;
import java.util.List;

public final class AdaptadorCasos {

    private AdaptadorCasos() {}

    public static CasoConcreto materializar(CasoAbstracto caso) {
        List<OperacionCarrito> ops = new ArrayList<>();
        
        // 1. Leer longitud del caso
        int longitud = Integer.parseInt(caso.valor("LONGITUD"));
        
        // 2. Materializar Operación 1
        String prod1 = caso.valor("OP1_PROD");
        int cant1 = traducirCantidad(caso.valor("OP1_CANT"));
        ops.add(OperacionCarrito.anadir(prod1, cant1));
        
        // 3. Materializar Operación 2 (si longitud >= 2)
        if (longitud >= 2) {
            String accion2 = caso.valor("OP2_ACCION");
            if (accion2.equals("ANADIR_MISMO")) {
                int cant2 = traducirCantidad(caso.valor("OP2_CANT"));
                ops.add(OperacionCarrito.anadir(prod1, cant2));
            } else if (accion2.equals("ANADIR_DISTINTO")) {
                int cant2 = traducirCantidad(caso.valor("OP2_CANT"));
                String prod2 = prod1.equals("manzana") ? "naranja" : "manzana";
                ops.add(OperacionCarrito.anadir(prod2, cant2));
            } else if (accion2.equals("ELIMINAR_OP1")) {
                ops.add(OperacionCarrito.eliminar(prod1));
            }
        }
        
        // 4. Materializar Operación 3 (si longitud == 3) ... (completar según tu lógica)

        return new CasoConcreto(caso.getId(), ops);
    }

    private static int traducirCantidad(String cantidadAbstracta) {
        switch (cantidadAbstracta) {
            case "MINIMA": return 1;
            case "NORMAL": return 2;
            case "ALTA": return 5;
            default: return 0; // Para INACTIVA o NINGUNA
        }
    }
}