package carrito;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Lee una salida tabular con cabecera.
 *
 * Admite como separador tabulador, punto y coma o coma. Esto permite trabajar
 * con una salida tabulada de PICT o con un fichero CSV exportado desde ACTS.
 * Los nombres de parametros no deben contener el separador elegido.
 */
public final class LectorCasos {
    private LectorCasos() {
    }

    public static List<CasoAbstracto> leer(Path ruta) throws IOException {
        List<String> lineas = Files.readAllLines(ruta, StandardCharsets.UTF_8);
        List<String> utiles = new ArrayList<>();
        for (String linea : lineas) {
            String limpia = linea.strip();
            if (!limpia.isEmpty() && !limpia.startsWith("#")) {
                utiles.add(linea);
            }
        }

        if (utiles.isEmpty()) {
            throw new IllegalArgumentException("El fichero de casos esta vacio: " + ruta);
        }

        String cabecera = utiles.get(0);
        String separador = detectarSeparador(cabecera);
        String[] parametros = separar(cabecera, separador);

        List<CasoAbstracto> casos = new ArrayList<>();
        int numeroCaso = 1;
        for (int i = 1; i < utiles.size(); i++) {
            String[] valores = separar(utiles.get(i), separador);
            if (valores.length != parametros.length) {
                throw new IllegalArgumentException(
                        "Numero de columnas inesperado en la linea " + (i + 1)
                                + ": esperadas=" + parametros.length
                                + ", obtenidas=" + valores.length);
            }

            Map<String, String> mapa = new LinkedHashMap<>();
            for (int j = 0; j < parametros.length; j++) {
                mapa.put(parametros[j].trim(), valores[j].trim());
            }
            casos.add(new CasoAbstracto("TC-" + numeroCaso, mapa));
            numeroCaso++;
        }
        return casos;
    }

    private static String detectarSeparador(String cabecera) {
        if (cabecera.contains("\t")) {
            return "\t";
        }
        if (cabecera.contains(";")) {
            return ";";
        }
        if (cabecera.contains(",")) {
            return ",";
        }
        // Fallback para tablas separadas por dos o mas espacios.
        return "\\s{2,}";
    }

    private static String[] separar(String linea, String separador) {
        return linea.strip().split(separador, -1);
    }
}
